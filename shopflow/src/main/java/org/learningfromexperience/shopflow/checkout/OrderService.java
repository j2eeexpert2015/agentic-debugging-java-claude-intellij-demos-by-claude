package org.learningfromexperience.shopflow.checkout;

import org.learningfromexperience.shopflow.orders.CustomerOrder;
import org.learningfromexperience.shopflow.orders.OrderRepository;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;

/**
 * Cart checkout. Cart orders are paid on delivery.
 */
@Service
public class OrderService {

    private final CheckoutTransaction checkoutTransaction;
    private final CheckoutRequestRegistry checkoutRequests;
    private final OrderRepository orderRepository;

    public OrderService(CheckoutTransaction checkoutTransaction, CheckoutRequestRegistry checkoutRequests,
                        OrderRepository orderRepository) {
        this.checkoutTransaction = checkoutTransaction;
        this.checkoutRequests = checkoutRequests;
        this.orderRepository = orderRepository;
    }

    public CustomerOrder placeOrder(PlaceOrderRequest request) {
        return placeOrder(request, null);
    }

    public CustomerOrder placeOrder(PlaceOrderRequest request, String idempotencyKey) {
        if (idempotencyKey == null) {
            return checkoutTransaction.placeOrder(request);
        }
        CompletableFuture<Long> thisCheckout = new CompletableFuture<>();
        CompletableFuture<Long> earlierCheckout = checkoutRequests.claim(idempotencyKey, thisCheckout);
        if (earlierCheckout != null) {
            return orderRepository.findById(waitFor(earlierCheckout)).orElseThrow();
        }
        try {
            CustomerOrder order = checkoutTransaction.placeOrder(request);
            thisCheckout.complete(order.getId());
            return order;
        } catch (RuntimeException e) {
            checkoutRequests.release(idempotencyKey);
            thisCheckout.completeExceptionally(e);
            throw e;
        }
    }

    private static Long waitFor(CompletableFuture<Long> checkout) {
        try {
            return checkout.join();
        } catch (CompletionException e) {
            if (e.getCause() instanceof RuntimeException cause) {
                throw cause;
            }
            throw e;
        }
    }
}

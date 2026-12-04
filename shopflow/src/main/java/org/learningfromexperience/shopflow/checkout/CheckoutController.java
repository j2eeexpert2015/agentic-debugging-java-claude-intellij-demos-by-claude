package org.learningfromexperience.shopflow.checkout;

import org.learningfromexperience.shopflow.orders.CustomerOrder;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

@RestController
public class CheckoutController {

    private final OrderService orderService;

    public CheckoutController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/api/orders")
    @ResponseStatus(HttpStatus.CREATED)
    public OrderPlaced placeOrder(@RequestBody PlaceOrderRequest request,
                                  @RequestHeader(name = "Idempotency-Key", required = false) String idempotencyKey) {
        CustomerOrder order = orderService.placeOrder(request, idempotencyKey);
        return new OrderPlaced(order.getId(), order.getStatus().name(), order.getTotal());
    }

    public record OrderPlaced(Long orderId, String status, BigDecimal total) {
    }
}

package org.learningfromexperience.shopflow.checkout;

import org.learningfromexperience.shopflow.catalog.Product;
import org.learningfromexperience.shopflow.catalog.ProductRepository;
import org.learningfromexperience.shopflow.customers.Customer;
import org.learningfromexperience.shopflow.customers.CustomerRepository;
import org.learningfromexperience.shopflow.inventory.InventoryService;
import org.learningfromexperience.shopflow.notifications.OrderPlacedEvent;
import org.learningfromexperience.shopflow.orders.CustomerOrder;
import org.learningfromexperience.shopflow.orders.OrderLine;
import org.learningfromexperience.shopflow.orders.OrderRepository;
import org.learningfromexperience.shopflow.orders.OrderStatus;
import org.learningfromexperience.shopflow.pricing.PriceKey;
import org.learningfromexperience.shopflow.pricing.PricingService;
import org.learningfromexperience.shopflow.pricing.Region;
import org.learningfromexperience.shopflow.web.NotFoundException;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

/**
 * Cart checkout. Cart orders are paid on delivery.
 */
@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;
    private final InventoryService inventoryService;
    private final PricingService pricingService;
    private final FraudCheckService fraudCheckService;
    private final CheckoutRequestRegistry checkoutRequests;
    private final ApplicationEventPublisher eventPublisher;

    public OrderService(OrderRepository orderRepository, CustomerRepository customerRepository,
                        ProductRepository productRepository, InventoryService inventoryService,
                        PricingService pricingService, FraudCheckService fraudCheckService,
                        CheckoutRequestRegistry checkoutRequests, ApplicationEventPublisher eventPublisher) {
        this.orderRepository = orderRepository;
        this.customerRepository = customerRepository;
        this.productRepository = productRepository;
        this.inventoryService = inventoryService;
        this.pricingService = pricingService;
        this.fraudCheckService = fraudCheckService;
        this.checkoutRequests = checkoutRequests;
        this.eventPublisher = eventPublisher;
    }

    public CustomerOrder placeOrder(PlaceOrderRequest request) {
        return placeOrder(request, null);
    }

    public CustomerOrder placeOrder(PlaceOrderRequest request, String idempotencyKey) {
        if (idempotencyKey != null) {
            Optional<Long> previousOrder = checkoutRequests.orderFor(idempotencyKey);
            if (previousOrder.isPresent()) {
                return orderRepository.findById(previousOrder.get()).orElseThrow();
            }
        }
        if (request.items() == null || request.items().isEmpty()) {
            throw new IllegalArgumentException("The cart is empty");
        }
        Customer customer = customerRepository.findById(request.customerId())
                .orElseThrow(() -> new NotFoundException("Unknown customer " + request.customerId()));
        Region region = Region.fromNullable(request.region());

        CustomerOrder order = new CustomerOrder(customer, OrderStatus.PLACED, Instant.now());
        for (PlaceOrderRequest.Item item : request.items()) {
            if (item.quantity() < 1) {
                throw new IllegalArgumentException("Quantity must be at least 1");
            }
            Product product = productRepository.findById(item.productId())
                    .orElseThrow(() -> new NotFoundException("Unknown product " + item.productId()));
            order.addLine(product, item.quantity(), pricingService.priceFor(new PriceKey(product.getId(), region)));
        }
        fraudCheckService.check(customer, order.getTotal());

        CustomerOrder saved = saveOrderAndReserveStock(order);
        if (idempotencyKey != null) {
            checkoutRequests.remember(idempotencyKey, saved.getId());
        }
        return saved;
    }

    @Transactional
    public CustomerOrder saveOrderAndReserveStock(CustomerOrder order) {
        CustomerOrder saved = orderRepository.save(order);
        for (OrderLine line : saved.getLines()) {
            inventoryService.reserve(line.getProduct().getId(), line.getQuantity());
        }
        eventPublisher.publishEvent(new OrderPlacedEvent(saved.getId(), saved.getCustomer().getName(),
                saved.getCustomer().getEmail(), saved.getTotal()));
        return saved;
    }
}

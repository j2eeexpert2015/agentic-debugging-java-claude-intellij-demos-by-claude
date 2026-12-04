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

/**
 * One cart checkout as a single transaction: the order, its stock reservations and the confirmation event
 * either all happen or none of them do.
 *
 * <p>Fix for lesson 1: the transaction now starts in a separate bean, called through the Spring proxy.
 * Before, OrderService called its own @Transactional method with "this", which bypasses the proxy, so no
 * transaction was started at all.
 */
@Service
public class CheckoutTransaction {

    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;
    private final InventoryService inventoryService;
    private final PricingService pricingService;
    private final FraudCheckService fraudCheckService;
    private final ApplicationEventPublisher eventPublisher;

    public CheckoutTransaction(OrderRepository orderRepository, CustomerRepository customerRepository,
                               ProductRepository productRepository, InventoryService inventoryService,
                               PricingService pricingService, FraudCheckService fraudCheckService,
                               ApplicationEventPublisher eventPublisher) {
        this.orderRepository = orderRepository;
        this.customerRepository = customerRepository;
        this.productRepository = productRepository;
        this.inventoryService = inventoryService;
        this.pricingService = pricingService;
        this.fraudCheckService = fraudCheckService;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public CustomerOrder placeOrder(PlaceOrderRequest request) {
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

        CustomerOrder saved = orderRepository.save(order);
        for (OrderLine line : saved.getLines()) {
            inventoryService.reserve(line.getProduct().getId(), line.getQuantity());
        }
        eventPublisher.publishEvent(new OrderPlacedEvent(saved.getId(), customer.getName(),
                customer.getEmail(), saved.getTotal()));
        return saved;
    }
}

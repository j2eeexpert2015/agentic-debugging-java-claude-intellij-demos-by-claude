package org.learningfromexperience.shopflow.buynow;

import org.learningfromexperience.shopflow.catalog.Product;
import org.learningfromexperience.shopflow.catalog.ProductRepository;
import org.learningfromexperience.shopflow.customers.Customer;
import org.learningfromexperience.shopflow.customers.CustomerRepository;
import org.learningfromexperience.shopflow.inventory.InventoryService;
import org.learningfromexperience.shopflow.notifications.OrderPlacedEvent;
import org.learningfromexperience.shopflow.orders.CustomerOrder;
import org.learningfromexperience.shopflow.orders.OrderRepository;
import org.learningfromexperience.shopflow.orders.OrderStatus;
import org.learningfromexperience.shopflow.payment.PaymentService;
import org.learningfromexperience.shopflow.pricing.PriceKey;
import org.learningfromexperience.shopflow.pricing.PricingService;
import org.learningfromexperience.shopflow.pricing.Region;
import org.learningfromexperience.shopflow.web.NotFoundException;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

/**
 * "Buy now": one product, paid immediately with the customer's saved card.
 */
@Service
public class BuyNowService {

    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final InventoryService inventoryService;
    private final PricingService pricingService;
    private final PaymentService paymentService;
    private final ApplicationEventPublisher eventPublisher;

    public BuyNowService(CustomerRepository customerRepository, ProductRepository productRepository,
                         OrderRepository orderRepository, InventoryService inventoryService,
                         PricingService pricingService, PaymentService paymentService,
                         ApplicationEventPublisher eventPublisher) {
        this.customerRepository = customerRepository;
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
        this.inventoryService = inventoryService;
        this.pricingService = pricingService;
        this.paymentService = paymentService;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public CustomerOrder buyNow(BuyNowRequest request) {
        if (request.quantity() < 1) {
            throw new IllegalArgumentException("Quantity must be at least 1");
        }
        Customer customer = customerRepository.findById(request.customerId())
                .orElseThrow(() -> new NotFoundException("Unknown customer " + request.customerId()));
        Product product = productRepository.findById(request.productId())
                .orElseThrow(() -> new NotFoundException("Unknown product " + request.productId()));
        Region region = Region.fromNullable(request.region());

        CustomerOrder order = new CustomerOrder(customer, OrderStatus.PLACED, Instant.now());
        order.addLine(product, request.quantity(), pricingService.priceFor(new PriceKey(product.getId(), region)));
        orderRepository.save(order);
        inventoryService.reserve(product.getId(), request.quantity());

        eventPublisher.publishEvent(
                new OrderPlacedEvent(order.getId(), customer.getName(), customer.getEmail(), order.getTotal()));

        paymentService.charge(customer, order.getTotal());
        return order;
    }
}

package org.learningfromexperience.shopflow.demo;

import jakarta.persistence.EntityManager;
import org.learningfromexperience.shopflow.catalog.Product;
import org.learningfromexperience.shopflow.catalog.ProductRepository;
import org.learningfromexperience.shopflow.checkout.CheckoutRequestRegistry;
import org.learningfromexperience.shopflow.customers.Customer;
import org.learningfromexperience.shopflow.customers.CustomerRepository;
import org.learningfromexperience.shopflow.loyalty.CampaignService;
import org.learningfromexperience.shopflow.notifications.MailServer;
import org.learningfromexperience.shopflow.orders.CustomerOrder;
import org.learningfromexperience.shopflow.orders.OrderRepository;
import org.learningfromexperience.shopflow.orders.OrderStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Puts the shop back into the same known state: the catalog, two customers and their past orders,
 * with no cached prices, sent emails, remembered checkouts or running campaigns.
 * Used at start-up and by the "Reset demo data" button.
 *
 * <p>Resets run one at a time, each in its own transaction, and the next one starts only after the previous
 * one has committed. Until the start-up load has committed, other resets are refused.
 */
@Service
public class DemoDataService {

    static final long FIRST_ORDER_NUMBER = 1040;
    static final int ASHA_PAST_ORDERS = 40;

    private static final Logger log = LoggerFactory.getLogger(DemoDataService.class);

    private final EntityManager entityManager;
    private final ProductRepository productRepository;
    private final CustomerRepository customerRepository;
    private final OrderRepository orderRepository;
    private final CacheManager cacheManager;
    private final MailServer mailServer;
    private final CheckoutRequestRegistry checkoutRequests;
    private final CampaignService campaignService;
    private final TransactionTemplate transaction;

    /** Held around the whole transaction, including its commit. */
    private final ReentrantLock resetLock = new ReentrantLock();
    private volatile boolean ready;

    public DemoDataService(EntityManager entityManager, ProductRepository productRepository,
                           CustomerRepository customerRepository, OrderRepository orderRepository,
                           CacheManager cacheManager, MailServer mailServer,
                           CheckoutRequestRegistry checkoutRequests, CampaignService campaignService,
                           PlatformTransactionManager transactionManager) {
        this.entityManager = entityManager;
        this.productRepository = productRepository;
        this.customerRepository = customerRepository;
        this.orderRepository = orderRepository;
        this.cacheManager = cacheManager;
        this.mailServer = mailServer;
        this.checkoutRequests = checkoutRequests;
        this.campaignService = campaignService;
        this.transaction = new TransactionTemplate(transactionManager);
        // Never join a caller's transaction: the commit has to happen while the lock is still held.
        this.transaction.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
    }

    /** True once the start-up load of the demo data has committed. */
    public boolean isReady() {
        return ready;
    }

    /** The start-up load. The data is ready only if this returns normally, that is, after the commit. */
    void initialize() {
        resetAndCommit();
        ready = true;
    }

    /**
     * Resets the demo data, waiting first for any reset that is already running.
     *
     * @throws DemoDataNotReadyException while the start-up load has not committed yet
     */
    public void reset() {
        if (!ready) {
            log.warn("Demo data reset refused: start-up initialization has not committed yet");
            throw new DemoDataNotReadyException();
        }
        resetAndCommit();
    }

    private void resetAndCommit() {
        resetLock.lock();
        try {
            log.info("Demo data reset started");
            transaction.executeWithoutResult(status -> replaceDemoData());
            log.info("Demo data reset committed");
        } finally {
            resetLock.unlock();
        }
    }

    private void replaceDemoData() {
        entityManager.createQuery("delete from OrderLine").executeUpdate();
        entityManager.createQuery("delete from CustomerOrder").executeUpdate();
        entityManager.createQuery("delete from Product").executeUpdate();
        entityManager.createQuery("delete from Customer").executeUpdate();
        entityManager.createNativeQuery(
                "ALTER TABLE customer_order ALTER COLUMN id RESTART WITH " + FIRST_ORDER_NUMBER).executeUpdate();
        entityManager.createNativeQuery(
                "ALTER TABLE order_line ALTER COLUMN id RESTART WITH 1").executeUpdate();

        List<Product> products = productRepository.saveAll(catalog());

        Customer asha = customerRepository.save(
                new Customer("C-1001", "Asha Verma", "asha@example.com", new BigDecimal("100000.00")));
        Customer ravi = customerRepository.save(
                new Customer("C-1002", "Ravi Kumar", "ravi@example.com", new BigDecimal("4000.00")));

        Instant now = Instant.now();
        for (int i = ASHA_PAST_ORDERS - 1; i >= 0; i--) {
            CustomerOrder order = new CustomerOrder(asha, OrderStatus.SHIPPED,
                    now.minus(Duration.ofDays(3L * i + 2)).minus(Duration.ofMinutes(37L * i)));
            int lineCount = 1 + i % 3;
            for (int k = 0; k < lineCount; k++) {
                order.addLine(products.get((i * 3 + k) % products.size()), 1 + (i + k) % 2);
            }
            orderRepository.save(order);
        }
        CustomerOrder raviOrder = new CustomerOrder(ravi, OrderStatus.SHIPPED, now.minus(Duration.ofDays(9)));
        raviOrder.addLine(productRepository.findById("P-MOUSE").orElseThrow(), 1);
        orderRepository.save(raviOrder);

        cacheManager.getCacheNames().forEach(name -> {
            Cache cache = cacheManager.getCache(name);
            if (cache != null) {
                cache.clear();
            }
        });
        mailServer.clear();
        checkoutRequests.clear();
        campaignService.endCampaign();
    }

    private static List<Product> catalog() {
        return List.of(
                new Product("P-HEADPHONES", "Wireless Headphones",
                        "Over-ear, active noise cancelling, 30-hour battery", price("2999.00"), 1, "headphones.svg"),
                new Product("P-WATCH", "Smart Watch",
                        "AMOLED display, heart-rate and sleep tracking", price("4499.00"), 12, "smart-watch.svg"),
                new Product("P-BACKPACK", "Laptop Backpack",
                        "Water-resistant, fits 15.6\" laptops", price("1299.00"), 25, "backpack.svg"),
                new Product("P-KEYBOARD", "Mechanical Keyboard",
                        "Tactile switches, white backlight", price("3199.00"), 8, "keyboard.svg"),
                new Product("P-MOUSE", "Ergonomic Mouse",
                        "Wireless, silent clicks, 6 buttons", price("899.00"), 40, "mouse.svg"),
                new Product("P-HUB", "USB-C Hub",
                        "7-in-1: HDMI 4K, USB-A, SD card, 100 W PD", price("1599.00"), 3, "usb-c-hub.svg"),
                new Product("P-SPEAKER", "Bluetooth Speaker",
                        "Waterproof, 360° sound, 12-hour battery", price("2499.00"), 15, "speaker.svg"),
                new Product("P-WEBCAM", "Full HD Webcam",
                        "1080p, autofocus, built-in microphone", price("2199.00"), 6, "webcam.svg"));
    }

    private static BigDecimal price(String value) {
        return new BigDecimal(value);
    }
}

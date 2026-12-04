package org.learningfromexperience.shopflow.checkout;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.learningfromexperience.shopflow.demo.DemoDataService;
import org.learningfromexperience.shopflow.orders.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Scenario check for the duplicate order lesson. It passes while the course scenario is reproducible and is
 * run only with: mvnw.cmd verify -Pscenario-checks
 */
@SpringBootTest
@Tag("scenario-check")
class DuplicateCheckoutScenarioCheckTest {

    @Autowired
    private OrderService orderService;

    @Autowired
    private DemoDataService demoDataService;

    @Autowired
    private OrderRepository orderRepository;

    @BeforeEach
    void resetShop() {
        demoDataService.reset();
    }

    @Test
    @DisplayName("Duplicate order lesson: a retried large checkout with the same Idempotency-Key creates two orders")
    void retriedCheckoutCreatesTwoOrders() throws Exception {
        long ordersBefore = orderRepository.count();
        PlaceOrderRequest request = new PlaceOrderRequest("C-1002",
                List.of(new PlaceOrderRequest.Item("P-WATCH", 4)), "NORTH");
        String key = "retry-check-1";

        // Two dedicated threads, like two browser requests handled by two server threads.
        ExecutorService browserRequests = Executors.newFixedThreadPool(2);
        try {
            Future<?> first = browserRequests.submit(() -> orderService.placeOrder(request, key));
            Thread.sleep(1000);
            Future<?> retry = browserRequests.submit(() -> orderService.placeOrder(request, key));
            first.get();
            retry.get();
        } finally {
            browserRequests.shutdownNow();
        }

        assertEquals(ordersBefore + 2, orderRepository.count(), "orders after one checkout and its retry");
    }
}

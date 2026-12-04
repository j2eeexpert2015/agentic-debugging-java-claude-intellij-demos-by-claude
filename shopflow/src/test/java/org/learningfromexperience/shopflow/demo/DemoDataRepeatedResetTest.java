package org.learningfromexperience.shopflow.demo;

import org.junit.jupiter.api.Test;
import org.learningfromexperience.shopflow.catalog.ProductRepository;
import org.learningfromexperience.shopflow.customers.CustomerRepository;
import org.learningfromexperience.shopflow.orders.CustomerOrder;
import org.learningfromexperience.shopflow.orders.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.stream.LongStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class DemoDataRepeatedResetTest {

    @Autowired
    private DemoDataService demoDataService;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Test
    void everyResetGivesTheSameStartingState() {
        assertTrue(demoDataService.isReady());
        for (int i = 0; i < 5; i++) {
            demoDataService.reset();
            assertStartingState();
        }
    }

    @Test
    void simultaneousResetsAllSucceed() throws Exception {
        int callers = 8;
        ExecutorService threads = Executors.newFixedThreadPool(callers);
        try {
            CountDownLatch together = new CountDownLatch(1);
            List<Future<?>> resets = new ArrayList<>();
            for (int i = 0; i < callers; i++) {
                resets.add(threads.submit(() -> {
                    together.await();
                    for (int k = 0; k < 3; k++) {
                        demoDataService.reset();
                    }
                    return null;
                }));
            }
            together.countDown();
            for (Future<?> reset : resets) {
                reset.get(60, TimeUnit.SECONDS);
            }
        } finally {
            threads.shutdownNow();
        }
        assertStartingState();
    }

    private void assertStartingState() {
        assertEquals(8, productRepository.count());
        assertEquals(2, customerRepository.count());
        List<Long> orderNumbers = orderRepository.findAll().stream().map(CustomerOrder::getId).sorted().toList();
        long first = DemoDataService.FIRST_ORDER_NUMBER;
        assertEquals(LongStream.rangeClosed(first, first + DemoDataService.ASHA_PAST_ORDERS).boxed().toList(),
                orderNumbers);
    }
}

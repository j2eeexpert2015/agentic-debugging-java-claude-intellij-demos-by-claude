package org.learningfromexperience.shopflow.orders;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.learningfromexperience.shopflow.checkout.OrderService;
import org.learningfromexperience.shopflow.checkout.PlaceOrderRequest;
import org.learningfromexperience.shopflow.demo.DemoDataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Scenario check for the capstone lesson. It passes while the course scenario is reproducible and is
 * run only with: mvnw.cmd verify -Pscenario-checks
 */
@SpringBootTest
@Tag("scenario-check")
class RecentOrdersScenarioCheckTest {

    @Autowired
    private OrderService orderService;

    @Autowired
    private OrderHistoryService orderHistoryService;

    @Autowired
    private DemoDataService demoDataService;

    @BeforeEach
    void resetShop() {
        demoDataService.reset();
    }

    @Test
    @DisplayName("Capstone: Asha's new order is missing from My Orders, Ravi's new order is shown")
    void newOrderMissingOnlyForTheCustomerWithManyOrders() {
        Long ashaOrder = placeOneSpeaker("C-1001");
        Long raviOrder = placeOneSpeaker("C-1002");

        assertFalse(orderIds("C-1001").contains(ashaOrder), "Asha's new order in My Orders");
        assertTrue(orderIds("C-1002").contains(raviOrder), "Ravi's new order in My Orders");
    }

    private Long placeOneSpeaker(String customerId) {
        return orderService.placeOrder(new PlaceOrderRequest(customerId,
                List.of(new PlaceOrderRequest.Item("P-SPEAKER", 1)), "NORTH")).getId();
    }

    private List<Long> orderIds(String customerId) {
        return orderHistoryService.ordersOf(customerId).stream().map(OrderHistoryService.OrderView::id).toList();
    }
}

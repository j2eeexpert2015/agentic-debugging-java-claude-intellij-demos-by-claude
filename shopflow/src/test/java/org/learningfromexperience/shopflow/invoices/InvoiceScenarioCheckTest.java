package org.learningfromexperience.shopflow.invoices;

import org.hibernate.LazyInitializationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.learningfromexperience.shopflow.demo.DemoDataService;
import org.learningfromexperience.shopflow.orders.OrderHistoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Scenario check for the invoice lesson. It passes while the course scenario is reproducible and is
 * run only with: mvnw.cmd verify -Pscenario-checks
 */
@SpringBootTest
@Tag("scenario-check")
class InvoiceScenarioCheckTest {

    @Autowired
    private InvoiceController invoiceController;

    @Autowired
    private OrderHistoryService orderHistoryService;

    @Autowired
    private DemoDataService demoDataService;

    @BeforeEach
    void resetShop() {
        demoDataService.reset();
    }

    @Test
    @DisplayName("Invoice lesson: the order shows in My Orders, but its invoice fails")
    void orderShowsButInvoiceFails() {
        var orders = orderHistoryService.ordersOf("C-1002");
        assertFalse(orders.isEmpty(), "Ravi's orders");

        Long orderId = orders.get(0).id();
        assertThrows(LazyInitializationException.class, () -> invoiceController.invoice(orderId));
    }
}

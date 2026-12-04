package org.learningfromexperience.shopflow.buynow;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.learningfromexperience.shopflow.demo.DemoDataService;
import org.learningfromexperience.shopflow.notifications.MailServer;
import org.learningfromexperience.shopflow.orders.OrderRepository;
import org.learningfromexperience.shopflow.payment.PaymentDeclinedException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Scenario check for the order confirmation email lesson. It passes while the course scenario is reproducible
 * and is run only with: mvnw.cmd verify -Pscenario-checks
 */
@SpringBootTest
@Tag("scenario-check")
class BuyNowScenarioCheckTest {

    @Autowired
    private BuyNowService buyNowService;

    @Autowired
    private DemoDataService demoDataService;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private MailServer mailServer;

    @BeforeEach
    void resetShop() {
        demoDataService.reset();
    }

    @Test
    @DisplayName("Email lesson: a declined Buy now leaves no order, but the customer got a confirmation email")
    void declinedBuyNowStillSendsConfirmation() {
        long ordersBefore = orderRepository.count();

        assertThrows(PaymentDeclinedException.class,
                () -> buyNowService.buyNow(new BuyNowRequest("C-1002", "P-WATCH", 1, "NORTH")));

        assertEquals(ordersBefore, orderRepository.count(), "orders after the declined payment");
        assertEquals(1, mailServer.sentTo("ravi@example.com").size(), "emails sent to Ravi");
        assertTrue(mailServer.sentTo("ravi@example.com").get(0).subject().contains("is confirmed"));
    }
}

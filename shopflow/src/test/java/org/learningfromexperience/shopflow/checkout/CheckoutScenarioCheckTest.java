package org.learningfromexperience.shopflow.checkout;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.learningfromexperience.shopflow.catalog.ProductRepository;
import org.learningfromexperience.shopflow.demo.DemoDataService;
import org.learningfromexperience.shopflow.inventory.InsufficientStockException;
import org.learningfromexperience.shopflow.orders.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Scenario check for lesson 1. It passes while the course scenario is reproducible and is
 * run only with: mvnw.cmd verify -Pscenario-checks
 */
@SpringBootTest
@Tag("scenario-check")
class CheckoutScenarioCheckTest {

    @Autowired
    private OrderService orderService;

    @Autowired
    private DemoDataService demoDataService;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProductRepository productRepository;

    @BeforeEach
    void resetShop() {
        demoDataService.reset();
    }

    @Test
    @DisplayName("Lesson 1: a checkout rejected for stock still leaves an order and a stock change behind")
    void rejectedCheckoutLeavesOrderAndStockChangeBehind() {
        long ordersBefore = orderRepository.count();
        int backpacksBefore = productRepository.findById("P-BACKPACK").orElseThrow().getStock();

        PlaceOrderRequest request = new PlaceOrderRequest("C-1002", List.of(
                new PlaceOrderRequest.Item("P-BACKPACK", 1),
                new PlaceOrderRequest.Item("P-HEADPHONES", 2)));

        assertThrows(InsufficientStockException.class, () -> orderService.placeOrder(request));

        assertEquals(ordersBefore + 1, orderRepository.count(), "orders after the rejected checkout");
        assertEquals(backpacksBefore - 1, productRepository.findById("P-BACKPACK").orElseThrow().getStock(),
                "backpacks in stock after the rejected checkout");
    }
}

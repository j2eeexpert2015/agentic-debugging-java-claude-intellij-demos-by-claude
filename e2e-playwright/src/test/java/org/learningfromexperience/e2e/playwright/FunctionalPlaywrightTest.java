package org.learningfromexperience.e2e.playwright;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/**
 * Everything ShopFlow should do. These tests are expected to pass, except the capstone test
 * cartOrderAppearsInMyOrdersForAsha, which fails until the capstone lesson fixes the bug.
 */
class FunctionalPlaywrightTest extends ShopFlowPlaywrightTest {

    @Test
    @Tag("catalog")
    @DisplayName("Catalog shows all 8 products with prices and stock")
    void catalogShowsAllProductsWithPricesAndStock() {
        openShop();

        assertThat(page.locator("#product-grid .product")).hasCount(8);
        assertThat(priceOf("P-MOUSE")).hasText("₹899.00");
        assertThat(stockOf("P-HEADPHONES")).hasText("Only 1 left");
        assertThat(stockOf("P-BACKPACK")).hasText("25 in stock");
    }

    @Test
    @Tag("pricing")
    @DisplayName("South prices include the 3% surcharge")
    void southPricesIncludeTheSurcharge() {
        openShopIn("SOUTH");

        assertThat(priceOf("P-WATCH")).hasText("₹4,634.00");
        assertThat(priceOf("P-MOUSE")).hasText("₹926.00");
    }

    @Test
    @Tag("cart")
    @DisplayName("Cart adds quantities and totals them")
    void cartAddsQuantitiesAndTotals() {
        openShop();

        addToCart("P-MOUSE", 2);
        addToCart("P-BACKPACK", 1);
        assertThat(cartTotal()).hasText("₹3,097.00");
        assertThat(page.locator("[data-testid=cart-count]")).containsText("3");

        page.locator("[data-testid=cart-line-P-MOUSE] button[data-delta='-1']").click();
        assertThat(cartTotal()).hasText("₹2,198.00");
    }

    @Test
    @Tag("checkout")
    @Tag("customers")
    @DisplayName("Ravi's cart order appears in his My Orders")
    void cartOrderAppearsInMyOrdersForRavi() {
        openShop();
        selectCustomer("Ravi Kumar");
        addToCart("P-MOUSE", 1);

        String message = placeOrder();
        Assertions.assertThat(message).contains("placed");

        showMyOrders();
        Assertions.assertThat(orderIds()).contains(orderNumberIn(message));
        assertThat(orders().first().locator("[data-testid=order-status]")).hasText("Placed");
    }

    @Test
    @Tag("checkout")
    @Tag("customers")
    @Tag("capstone")
    @DisplayName("Asha's cart order appears in her My Orders")
    void cartOrderAppearsInMyOrdersForAsha() {
        openShop();
        selectCustomer("Asha Verma");
        addToCart("P-MOUSE", 1);

        String message = placeOrder();
        Assertions.assertThat(message).contains("placed");

        showMyOrders();
        Assertions.assertThat(orderIds()).contains(orderNumberIn(message));
    }

    @Test
    @Tag("buy-now")
    @DisplayName("Buy now pays and takes the item out of stock")
    void buyNowPaysAndReducesStock() {
        openShop();
        selectCustomer("Asha Verma");

        String message = buyNow("P-SPEAKER");

        Assertions.assertThat(message).contains("placed and paid");
        assertThat(stockOf("P-SPEAKER")).hasText("14 in stock");
    }

    @Test
    @Tag("orders")
    @Tag("customers")
    @Tag("loyalty")
    @DisplayName("My Orders lists each customer's orders with loyalty points and an invoice link")
    void myOrdersListsOrdersWithPointsAndInvoices() {
        openShop();
        selectCustomer("Asha Verma");
        showMyOrders();
        assertThat(orders()).hasCount(40);
        assertThat(orders().first().locator("[data-testid=order-points]")).containsText("points");
        assertThat(orders().first().locator("[data-testid=invoice-link]")).isVisible();

        selectCustomer("Ravi Kumar");
        assertThat(orders()).hasCount(1);
        assertThat(orders().first().locator("[data-testid=order-points]")).hasText("+8 points");
    }

    @Test
    @Tag("notifications")
    @DisplayName("A placed order sends an order confirmation email")
    void placedOrderSendsConfirmationEmail() {
        openShop();
        selectCustomer("Ravi Kumar");
        addToCart("P-MOUSE", 1);
        Long orderNumber = orderNumberIn(placeOrder());

        showNotifications();
        assertThat(emailSubjects().first()).hasText("Your order #" + orderNumber + " is confirmed!");
    }

    @Test
    @Tag("reset")
    @DisplayName("Reset demo data puts the stock back")
    void resetPutsTheStockBack() {
        openShop();
        selectCustomer("Asha Verma");
        buyNow("P-SPEAKER");
        assertThat(stockOf("P-SPEAKER")).hasText("14 in stock");

        resetFromTheUi();

        assertThat(stockOf("P-SPEAKER")).hasText("15 in stock");
    }
}

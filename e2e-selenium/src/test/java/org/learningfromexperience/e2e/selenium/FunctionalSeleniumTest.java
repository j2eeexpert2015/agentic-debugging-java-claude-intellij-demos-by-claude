package org.learningfromexperience.e2e.selenium;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Everything ShopFlow should do. These tests are expected to pass, except the capstone test
 * cartOrderAppearsInMyOrdersForAsha, which fails until the capstone lesson fixes the bug.
 */
class FunctionalSeleniumTest extends ShopFlowSeleniumTest {

    @Test
    @Tag("catalog")
    @DisplayName("Catalog shows all 8 products with prices and stock")
    void catalogShowsAllProductsWithPricesAndStock() {
        openShop();

        expectCount("products", () -> driver.findElements(org.openqa.selenium.By.cssSelector("#product-grid .product")).size(), 8);
        expectText("mouse price", priceOf("P-MOUSE"), "₹899.00");
        expectText("headphones stock", stockOf("P-HEADPHONES"), "Only 1 left");
        expectText("backpack stock", stockOf("P-BACKPACK"), "25 in stock");
    }

    @Test
    @Tag("pricing")
    @DisplayName("South prices include the 3% surcharge")
    void southPricesIncludeTheSurcharge() throws Exception {
        openShopIn("SOUTH");

        expectText("smart watch price in South", priceOf("P-WATCH"), "₹4,634.00");
        expectText("mouse price in South", priceOf("P-MOUSE"), "₹926.00");
    }

    @Test
    @Tag("cart")
    @DisplayName("Cart adds quantities and totals them")
    void cartAddsQuantitiesAndTotals() {
        openShop();

        addToCart("P-MOUSE", 2);
        addToCart("P-BACKPACK", 1);
        expectText("cart total", cartTotal(), "₹3,097.00");
        expectTextContains("cart count", () -> byTestId("cart-count").getText(), "3");

        decreaseInCart("P-MOUSE");
        expectText("cart total after removing one mouse", cartTotal(), "₹2,198.00");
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
        assertThat(message).contains("placed");

        showMyOrders();
        assertThat(orderIds()).contains(orderNumberIn(message));
        expectText("status of the newest order",
                () -> orders().get(0).findElement(testId("order-status")).getText(), "Placed");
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
        assertThat(message).contains("placed");

        showMyOrders();
        assertThat(orderIds()).contains(orderNumberIn(message));
    }

    @Test
    @Tag("buy-now")
    @DisplayName("Buy now pays and takes the item out of stock")
    void buyNowPaysAndReducesStock() {
        openShop();
        selectCustomer("Asha Verma");

        String message = buyNow("P-SPEAKER");

        assertThat(message).contains("placed and paid");
        expectText("speaker stock", stockOf("P-SPEAKER"), "14 in stock");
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
        expectCount("Asha's orders", () -> orders().size(), 40);
        expectTextContains("points of the newest order",
                () -> orders().get(0).findElement(testId("order-points")).getText(), "points");
        assertThat(orders().get(0).findElement(testId("invoice-link")).isDisplayed()).isTrue();

        selectCustomer("Ravi Kumar");
        expectCount("Ravi's orders", () -> orders().size(), 1);
        expectText("points of Ravi's order",
                () -> orders().get(0).findElement(testId("order-points")).getText(), "+8 points");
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
        expectText("newest email", () -> emailSubjects().get(0), "Your order #" + orderNumber + " is confirmed!");
    }

    @Test
    @Tag("reset")
    @DisplayName("Reset demo data puts the stock back")
    void resetPutsTheStockBack() {
        openShop();
        selectCustomer("Asha Verma");
        buyNow("P-SPEAKER");
        expectText("speaker stock after Buy now", stockOf("P-SPEAKER"), "14 in stock");

        resetFromTheUi();

        expectText("speaker stock after reset", stockOf("P-SPEAKER"), "15 in stock");
    }
}

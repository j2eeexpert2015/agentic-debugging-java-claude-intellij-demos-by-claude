package org.learningfromexperience.e2e.playwright;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/**
 * The correct behaviour for each course lesson whose problem shows in the browser.
 * On the main branch these tests FAIL, because the problems are there on purpose.
 * On the solutions branch they pass.
 */
@Tag("lesson-symptoms")
class LessonSymptomsPlaywrightTest extends ShopFlowPlaywrightTest {

    @Test
    @DisplayName("Lesson 1: a checkout that fails for stock leaves no order and no stock change")
    void failedCheckoutLeavesNothingBehind() {
        openShop();
        selectCustomer("Ravi Kumar");
        addToCart("P-BACKPACK", 1);
        addToCart("P-HEADPHONES", 2);

        String message = placeOrder();
        Assertions.assertThat(message).contains("Not enough stock");

        assertThat(stockOf("P-BACKPACK")).hasText("25 in stock");
        showMyOrders();
        assertThat(orders()).hasCount(1);
    }

    @Test
    @DisplayName("Lesson 6: West shows West prices after East was viewed")
    void westShowsWestPricesAfterEast() {
        openShop();
        selectRegion("EAST");
        assertThat(priceOf("P-HEADPHONES")).hasText("₹2,999.00");

        selectRegion("WEST");
        assertThat(priceOf("P-HEADPHONES")).hasText("₹3,149.00");
    }

    @Test
    @DisplayName("Lesson 9: an order's invoice opens")
    void invoiceOpens() {
        openShop();
        selectCustomer("Ravi Kumar");
        showMyOrders();
        String invoiceUrl = orders().first().locator("[data-testid=invoice-link]").getAttribute("href");

        page.navigate(baseUrl() + invoiceUrl);

        assertThat(page.locator("h2")).containsText("Invoice #");
    }

    @Test
    @DisplayName("Lesson 10: a declined Buy now sends no order confirmation email")
    void declinedBuyNowSendsNoConfirmation() {
        openShop();
        selectCustomer("Ravi Kumar");

        String message = buyNow("P-WATCH");
        Assertions.assertThat(message).contains("declined");

        showNotifications();
        assertThat(emailSubjects()).hasCount(0);
    }

    @Test
    @DisplayName("Lesson 12: a large checkout that the browser retries creates one order")
    void retriedCheckoutCreatesOneOrder() {
        openShop();
        selectCustomer("Ravi Kumar");
        addToCart("P-WATCH", 4);

        String message = placeOrder();
        Assertions.assertThat(message).contains("placed");

        showMyOrders();
        assertThat(orders()).hasCount(2);
    }
}

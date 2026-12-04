package org.learningfromexperience.e2e.selenium;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * The correct behaviour for each course lesson whose problem shows in the browser.
 * On the main branch these tests FAIL, because the problems are there on purpose.
 * On the solutions branch they pass.
 */
@Tag("lesson-symptoms")
class LessonSymptomsSeleniumTest extends ShopFlowSeleniumTest {

    @Test
    @DisplayName("Lesson 1: a checkout that fails for stock leaves no order and no stock change")
    void failedCheckoutLeavesNothingBehind() {
        openShop();
        selectCustomer("Ravi Kumar");
        addToCart("P-BACKPACK", 1);
        addToCart("P-HEADPHONES", 2);

        String message = placeOrder();
        assertThat(message).contains("Not enough stock");

        expectText("backpack stock", stockOf("P-BACKPACK"), "25 in stock");
        showMyOrders();
        expectCount("Ravi's orders", () -> orders().size(), 1);
    }

    @Test
    @DisplayName("Lesson 6: West shows West prices after East was viewed")
    void westShowsWestPricesAfterEast() {
        openShop();
        selectRegion("EAST");
        expectText("headphones price in East", priceOf("P-HEADPHONES"), "₹2,999.00");

        selectRegion("WEST");
        expectText("headphones price in West", priceOf("P-HEADPHONES"), "₹3,149.00");
    }

    @Test
    @DisplayName("Lesson 9: an order's invoice opens")
    void invoiceOpens() {
        openShop();
        selectCustomer("Ravi Kumar");
        showMyOrders();
        String invoiceUrl = orders().get(0).findElement(testId("invoice-link")).getDomAttribute("href");

        driver.get(baseUrl() + invoiceUrl);

        expectTextContains("invoice heading",
                () -> driver.findElement(By.tagName("h2")).getText(), "Invoice #");
    }

    @Test
    @DisplayName("Lesson 10: a declined Buy now sends no order confirmation email")
    void declinedBuyNowSendsNoConfirmation() {
        openShop();
        selectCustomer("Ravi Kumar");

        String message = buyNow("P-WATCH");
        assertThat(message).contains("declined");

        showNotifications();
        expectCount("emails to Ravi", () -> emailSubjects().size(), 0);
    }

    @Test
    @DisplayName("Lesson 12: a large checkout that the browser retries creates one order")
    void retriedCheckoutCreatesOneOrder() {
        openShop();
        selectCustomer("Ravi Kumar");
        addToCart("P-WATCH", 4);

        String message = placeOrder();
        assertThat(message).contains("placed");

        showMyOrders();
        expectCount("Ravi's orders", () -> orders().size(), 2);
    }
}

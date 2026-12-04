package org.learningfromexperience.e2e.selenium;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.learningfromexperience.shopflow.ShopFlowApplication;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.function.Supplier;

/**
 * Starts ShopFlow on a random port in the same JVM and drives it with Selenium WebDriver (Chrome; the driver is
 * set up by Selenium Manager). Every test starts from freshly reset demo data in a new browser.
 * Run with -De2e.headed=true to watch the browser.
 */
@SpringBootTest(classes = ShopFlowApplication.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Tag("e2e")
abstract class ShopFlowSeleniumTest {

    static final boolean HEADED = Boolean.getBoolean("e2e.headed");
    static final Duration EXPECTATION_TIMEOUT = Duration.ofSeconds(5);
    static final Duration ACTION_TIMEOUT = Duration.ofSeconds(20);

    @Value("${local.server.port}")
    private int port;

    protected WebDriver driver;

    @BeforeEach
    void freshShopAndBrowser() throws Exception {
        resetDemoData();
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--window-size=1360,900");
        if (!HEADED) {
            options.addArguments("--headless=new");
        }
        driver = new ChromeDriver(options);
    }

    @AfterEach
    void closeBrowser() {
        if (driver != null) {
            driver.quit();
        }
    }

    /* ---------- Navigation ---------- */

    protected String baseUrl() {
        return "http://localhost:" + port;
    }

    protected void openShop() {
        driver.get(baseUrl());
        waitUntil(ACTION_TIMEOUT, () -> driver.findElements(By.cssSelector("#product-grid .product")).size() == 8);
    }

    /** Opens the shop with a delivery region already chosen, so the first catalog load is for that region. */
    protected void openShopIn(String region) throws Exception {
        driver.get(baseUrl());
        ((JavascriptExecutor) driver).executeScript(
                "try { localStorage.setItem('shopflow.region', arguments[0]); } catch (e) {}", region);
        resetDemoData();
        openShop();
    }

    protected void showMyOrders() {
        byTestId("nav-orders").click();
        waitUntil(ACTION_TIMEOUT, () -> !driver.findElements(
                By.cssSelector("#order-list .order, #order-list .orders-empty")).isEmpty());
    }

    protected void showNotifications() {
        byTestId("nav-notifications").click();
        waitUntil(ACTION_TIMEOUT, () -> !driver.findElements(
                By.cssSelector("#email-list .email, #email-list .orders-empty")).isEmpty());
    }

    /* ---------- Actions ---------- */

    protected void selectCustomer(String name) {
        new Select(byTestId("customer-select")).selectByVisibleText(name);
    }

    protected void selectRegion(String regionId) {
        new Select(byTestId("region-select")).selectByValue(regionId);
    }

    protected void addToCart(String productId, int times) {
        for (int i = 0; i < times; i++) {
            product(productId).findElement(testId("add-to-cart")).click();
        }
    }

    /** Clicks Place order and returns the text of the success or error message that follows. */
    protected String placeOrder() {
        clearMessages();
        byTestId("place-order").click();
        return waitForResultMessage();
    }

    /** Clicks Buy now on a product and returns the text of the success or error message that follows. */
    protected String buyNow(String productId) {
        clearMessages();
        product(productId).findElement(testId("buy-now")).click();
        return waitForResultMessage();
    }

    protected void resetFromTheUi() {
        clearMessages();
        byTestId("reset-demo-data").click();
        waitUntil(ACTION_TIMEOUT, () -> !driver.findElements(testId("toast-info")).isEmpty());
    }

    protected void decreaseInCart(String productId) {
        byTestId("cart-line-" + productId).findElement(By.cssSelector("button[data-delta='-1']")).click();
    }

    /* ---------- Reading the page ---------- */

    protected WebElement product(String productId) {
        return byTestId("product-" + productId);
    }

    protected Supplier<String> priceOf(String productId) {
        return () -> product(productId).findElement(testId("price")).getText();
    }

    protected Supplier<String> stockOf(String productId) {
        return () -> product(productId).findElement(testId("stock-badge")).getText();
    }

    protected Supplier<String> cartTotal() {
        return () -> byTestId("cart-total").getText();
    }

    protected List<WebElement> orders() {
        return driver.findElements(By.cssSelector("#order-list .order"));
    }

    protected List<Long> orderIds() {
        return orders().stream()
                .map(order -> Long.valueOf(order.getDomAttribute("data-testid").substring("order-".length())))
                .toList();
    }

    protected List<String> emailSubjects() {
        return driver.findElements(testId("email-subject")).stream().map(WebElement::getText).toList();
    }

    protected static Long orderNumberIn(String message) {
        return Long.valueOf(message.replaceAll(".*#(\\d+).*", "$1"));
    }

    /* ---------- Expectations that wait, then fail as an assertion ---------- */

    protected void expectText(String what, Supplier<String> actual, String expected) {
        expect(what, actual, expected, () -> expected.equals(actual.get()));
    }

    protected void expectTextContains(String what, Supplier<String> actual, String expected) {
        expect(what, actual, "text containing \"" + expected + "\"", () -> actual.get().contains(expected));
    }

    protected void expectCount(String what, Supplier<Integer> actual, int expected) {
        expect(what, actual, expected, () -> actual.get() == expected);
    }

    private void expect(String what, Supplier<?> actual, Object expected, Supplier<Boolean> condition) {
        try {
            waitUntil(EXPECTATION_TIMEOUT, condition);
        } catch (TimeoutException e) {
            throw new AssertionError(what + ": expected <" + expected + "> but was <" + safely(actual) + ">");
        }
    }

    /* ---------- Helpers ---------- */

    protected WebElement byTestId(String testId) {
        return driver.findElement(testId(testId));
    }

    protected static By testId(String testId) {
        return By.cssSelector("[data-testid='" + testId + "']");
    }

    private void waitUntil(Duration timeout, Supplier<Boolean> condition) {
        new WebDriverWait(driver, timeout)
                .ignoring(org.openqa.selenium.StaleElementReferenceException.class)
                .ignoring(org.openqa.selenium.NoSuchElementException.class)
                .until(d -> condition.get());
    }

    private static Object safely(Supplier<?> supplier) {
        try {
            return supplier.get();
        } catch (RuntimeException e) {
            return "(not found)";
        }
    }

    private void clearMessages() {
        ((JavascriptExecutor) driver).executeScript("document.getElementById('toasts').innerHTML = '';");
    }

    /**
     * Waits for the success or error message and returns its text. The message fades in, and Selenium's getText()
     * returns "" while an element is still transparent, so this reads textContent instead.
     */
    private String waitForResultMessage() {
        By message = By.cssSelector("[data-testid='toast-success'], [data-testid='toast-error']");
        waitUntil(ACTION_TIMEOUT, () -> !messageText(message).isEmpty());
        return messageText(message);
    }

    private String messageText(By message) {
        List<WebElement> messages = driver.findElements(message);
        if (messages.isEmpty()) {
            return "";
        }
        String text = messages.get(0).getDomProperty("textContent");
        return text == null ? "" : text.trim();
    }

    private void resetDemoData() throws Exception {
        HttpResponse<Void> response = HttpClient.newHttpClient().send(
                HttpRequest.newBuilder(URI.create(baseUrl() + "/api/demo/reset"))
                        .POST(HttpRequest.BodyPublishers.noBody())
                        .build(),
                HttpResponse.BodyHandlers.discarding());
        if (response.statusCode() != 204) {
            throw new IllegalStateException("Reset demo data failed with HTTP " + response.statusCode());
        }
    }
}

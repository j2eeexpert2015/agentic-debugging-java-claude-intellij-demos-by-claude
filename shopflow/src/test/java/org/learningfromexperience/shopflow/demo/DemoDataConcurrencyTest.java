package org.learningfromexperience.shopflow.demo;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.learningfromexperience.shopflow.ShopFlowApplication;
import org.learningfromexperience.shopflow.catalog.ProductRepository;
import org.learningfromexperience.shopflow.orders.OrderRepository;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.server.context.WebServerInitializedEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.support.GenericApplicationContext;
import org.springframework.transaction.TransactionExecution;
import org.springframework.transaction.TransactionExecutionListener;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Resets that overlap the start-up load or each other. Each test starts its own ShopFlow with its own database
 * and holds a transaction just before its commit, so the overlap happens every time.
 */
@Timeout(120)
class DemoDataConcurrencyTest {

    private static final long WAIT_SECONDS = 60;

    private final CommitGate gate = new CommitGate();
    private final CompletableFuture<Integer> port = new CompletableFuture<>();
    private final HttpClient http = HttpClient.newHttpClient();
    private FutureTask<ConfigurableApplicationContext> startUp;

    @AfterEach
    void stopShop() throws Exception {
        gate.releaseAll();
        if (startUp != null) {
            startUp.get(WAIT_SECONDS, TimeUnit.SECONDS).close();
        }
    }

    @Test
    void isNotReadyAndRefusesResetsUntilTheStartUpLoadHasCommitted() throws Exception {
        Hold startUpCommit = gate.holdNextCommit();
        startShop();
        startUpCommit.awaitReached();

        HttpResponse<String> readiness = get("/api/demo/ready");
        assertEquals(503, readiness.statusCode());
        assertTrue(readiness.body().contains("INITIALIZING"), readiness.body());
        assertEquals(503, postReset().statusCode());
        assertEquals(1, gate.begun.get(), "the refused reset must not open a transaction");

        startUpCommit.release();
        ConfigurableApplicationContext shop = startUp.get(WAIT_SECONDS, TimeUnit.SECONDS);

        readiness = get("/api/demo/ready");
        assertEquals(200, readiness.statusCode());
        assertTrue(readiness.body().contains("READY"), readiness.body());
        assertEquals(204, postReset().statusCode());
        assertEquals(8, shop.getBean(ProductRepository.class).count());
    }

    @Test
    void aSecondResetStartsOnlyAfterTheFirstHasCommitted() throws Exception {
        startShop();
        ConfigurableApplicationContext shop = startUp.get(WAIT_SECONDS, TimeUnit.SECONDS);
        DemoDataService demoData = shop.getBean(DemoDataService.class);

        Hold firstCommit = gate.holdNextCommit();
        int begunBefore = gate.begun.get();
        FutureTask<Void> first = new FutureTask<>(demoData::reset, null);
        new Thread(first, "first-reset").start();
        firstCommit.awaitReached();

        FutureTask<Void> second = new FutureTask<>(demoData::reset, null);
        Thread secondThread = new Thread(second, "second-reset");
        secondThread.start();
        // Poll until the second reset is parked on the lock (or has wrongly got past it).
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(WAIT_SECONDS);
        while (secondThread.getState() != Thread.State.WAITING && gate.begun.get() == begunBefore + 1
                && !second.isDone() && System.nanoTime() < deadline) {
            Thread.onSpinWait();
        }

        assertEquals(begunBefore + 1, gate.begun.get(), "transactions begun while the first reset is uncommitted");
        assertEquals(Thread.State.WAITING, secondThread.getState());
        assertFalse(second.isDone());

        firstCommit.release();
        first.get(WAIT_SECONDS, TimeUnit.SECONDS);
        second.get(WAIT_SECONDS, TimeUnit.SECONDS);
        assertEquals(8, shop.getBean(ProductRepository.class).count());
        assertEquals(DemoDataService.ASHA_PAST_ORDERS + 1, shop.getBean(OrderRepository.class).count());
    }

    private void startShop() {
        SpringApplicationBuilder shop = new SpringApplicationBuilder(ShopFlowApplication.class)
                .main(ShopFlowApplication.class)
                .initializers(context -> ((GenericApplicationContext) context)
                        .registerBean(TransactionExecutionListener.class, () -> gate))
                .listeners((ApplicationListener<WebServerInitializedEvent>) event ->
                        port.complete(event.getWebServer().getPort()));
        String database = "jdbc:h2:mem:shopflow-" + UUID.randomUUID();
        startUp = new FutureTask<>(() -> shop.run("--server.port=0", "--spring.datasource.url=" + database));
        new Thread(startUp, "shop-start-up").start();
    }

    private HttpResponse<String> get(String path) throws Exception {
        return send(HttpRequest.newBuilder(uri(path)).GET());
    }

    private HttpResponse<String> postReset() throws Exception {
        return send(HttpRequest.newBuilder(uri("/api/demo/reset")).POST(HttpRequest.BodyPublishers.noBody()));
    }

    private URI uri(String path) throws Exception {
        return URI.create("http://localhost:" + port.get(WAIT_SECONDS, TimeUnit.SECONDS) + path);
    }

    private HttpResponse<String> send(HttpRequest.Builder request) throws Exception {
        return http.send(request.build(), HttpResponse.BodyHandlers.ofString());
    }

    /** Counts the transactions that begin, and can hold one of them just before it commits. */
    private static class CommitGate implements TransactionExecutionListener {

        final AtomicInteger begun = new AtomicInteger();
        private final AtomicReference<Hold> next = new AtomicReference<>();
        private volatile Hold latest;

        Hold holdNextCommit() {
            Hold hold = new Hold();
            latest = hold;
            next.set(hold);
            return hold;
        }

        void releaseAll() {
            next.set(null);
            if (latest != null) {
                latest.release();
            }
        }

        @Override
        public void beforeBegin(TransactionExecution transaction) {
            begun.incrementAndGet();
        }

        @Override
        public void beforeCommit(TransactionExecution transaction) {
            Hold hold = next.getAndSet(null);
            if (hold != null) {
                hold.reached.countDown();
                await(hold.released);
            }
        }
    }

    private static class Hold {

        private final CountDownLatch reached = new CountDownLatch(1);
        private final CountDownLatch released = new CountDownLatch(1);

        void awaitReached() {
            await(reached);
        }

        void release() {
            released.countDown();
        }
    }

    private static void await(CountDownLatch latch) {
        try {
            if (!latch.await(WAIT_SECONDS, TimeUnit.SECONDS)) {
                throw new IllegalStateException("Timed out waiting for the other thread");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        }
    }
}

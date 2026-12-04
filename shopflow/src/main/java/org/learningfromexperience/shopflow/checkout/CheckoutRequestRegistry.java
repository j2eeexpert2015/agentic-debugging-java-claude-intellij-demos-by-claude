package org.learningfromexperience.shopflow.checkout;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Remembers each checkout request (identified by its Idempotency-Key header) from the moment it starts,
 * so a browser that retries a checkout gets the same order back instead of a second one.
 *
 * <p>Fix for lesson 12: the key is claimed atomically before any work starts. Before, it was only stored
 * after the order had been placed, so a retry that arrived during the risk review was not recognised.
 */
@Component
public class CheckoutRequestRegistry {

    private final Map<String, CompletableFuture<Long>> orderIdByKey = new ConcurrentHashMap<>();

    /**
     * Claims the key for a new checkout. Returns null if this caller now owns the key,
     * or the earlier checkout's future order id if the key was already claimed.
     */
    public CompletableFuture<Long> claim(String idempotencyKey, CompletableFuture<Long> newCheckout) {
        return orderIdByKey.putIfAbsent(idempotencyKey, newCheckout);
    }

    /** Frees the key after a failed checkout, so the customer can try again. */
    public void release(String idempotencyKey) {
        orderIdByKey.remove(idempotencyKey);
    }

    public void clear() {
        orderIdByKey.clear();
    }
}

package org.learningfromexperience.shopflow.checkout;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Remembers which order each checkout request (identified by its Idempotency-Key header) produced,
 * so a browser that retries a checkout gets the same order back instead of a second one.
 */
@Component
public class CheckoutRequestRegistry {

    private final Map<String, Long> orderIdByKey = new ConcurrentHashMap<>();

    public Optional<Long> orderFor(String idempotencyKey) {
        return Optional.ofNullable(orderIdByKey.get(idempotencyKey));
    }

    public void remember(String idempotencyKey, Long orderId) {
        orderIdByKey.put(idempotencyKey, orderId);
    }

    public void clear() {
        orderIdByKey.clear();
    }
}

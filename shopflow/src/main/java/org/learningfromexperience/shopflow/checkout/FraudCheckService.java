package org.learningfromexperience.shopflow.checkout;

import org.learningfromexperience.shopflow.customers.Customer;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * Asks the external risk provider to review large orders before they are accepted.
 * The demo simulates the provider's response time.
 */
@Service
public class FraudCheckService {

    static final BigDecimal REVIEW_THRESHOLD = new BigDecimal("15000.00");
    private static final long PROVIDER_RESPONSE_MILLIS = 3000;

    public void check(Customer customer, BigDecimal orderTotal) {
        if (orderTotal.compareTo(REVIEW_THRESHOLD) > 0) {
            callRiskProvider(customer, orderTotal);
        }
    }

    private void callRiskProvider(Customer customer, BigDecimal orderTotal) {
        try {
            Thread.sleep(PROVIDER_RESPONSE_MILLIS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Risk review interrupted", e);
        }
    }
}

package org.learningfromexperience.debugginglab.discountbatch;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Scenario check for the conditional breakpoint lesson. It passes while the course scenario is reproducible and
 * is run only with: mvnw.cmd verify -Pscenario-checks
 */
@Tag("scenario-check")
class DiscountBatchScenarioCheckTest {

    @Test
    @DisplayName("Discount lesson: Gold customer CUST-0427 (7 years) gets 2% while Gold customer CUST-0900 gets 17%")
    void oneGoldCustomerGetsTheWrongDiscount() {
        List<DiscountResult> results = DiscountBatchApplication.run();

        assertEquals(1000, results.size(), "customers processed");
        assertEquals(17, percentOf(results, "CUST-0900"), "discount of CUST-0900");
        assertEquals(2, percentOf(results, "CUST-0427"), "discount of CUST-0427");
    }

    private static int percentOf(List<DiscountResult> results, String customerId) {
        return results.stream()
                .filter(r -> r.customer().customerId().equals(customerId))
                .findFirst()
                .orElseThrow()
                .percent();
    }
}

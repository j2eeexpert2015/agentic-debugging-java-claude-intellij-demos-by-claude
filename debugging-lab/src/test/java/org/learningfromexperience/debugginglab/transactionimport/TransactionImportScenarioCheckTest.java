package org.learningfromexperience.debugginglab.transactionimport;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Scenario check for the exception breakpoint lesson. It passes while the course scenario is reproducible and is
 * run only with: mvnw.cmd verify -Pscenario-checks
 */
@Tag("scenario-check")
class TransactionImportScenarioCheckTest {

    @Test
    @DisplayName("Import lesson: 200 transactions read, 199 imported, 0 rejected")
    void oneTransactionDisappearsWithoutAnError() {
        ImportSummary summary = new TransactionImporter().importFile(TransactionImportApplication.TRANSACTION_FILE);

        assertEquals(200, summary.read(), "read");
        assertEquals(199, summary.imported(), "imported");
        assertEquals(0, summary.rejected(), "rejected");
    }
}

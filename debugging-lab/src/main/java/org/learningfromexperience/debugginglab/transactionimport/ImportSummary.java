package org.learningfromexperience.debugginglab.transactionimport;

import java.math.BigDecimal;

public record ImportSummary(int read, int imported, int rejected, BigDecimal importedTotal) {
}

package org.learningfromexperience.debugginglab.transactionimport;

import java.math.BigDecimal;

/**
 * Business rules a transaction must meet before it is booked.
 */
public class TransactionValidator {

    public boolean isValid(Transaction transaction) {
        return transaction.amount().compareTo(BigDecimal.ZERO) != 0
                && !transaction.description().isBlank()
                && transaction.account().startsWith("ACC-");
    }
}

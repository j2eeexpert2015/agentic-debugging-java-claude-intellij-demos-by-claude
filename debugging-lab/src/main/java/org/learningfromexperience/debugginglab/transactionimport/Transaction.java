package org.learningfromexperience.debugginglab.transactionimport;

import java.math.BigDecimal;
import java.time.LocalDate;

public record Transaction(String transactionId, LocalDate date, String account, BigDecimal amount, String description) {
}

package org.learningfromexperience.debugginglab.discountbatch;

import java.math.BigDecimal;

public record DiscountResult(Customer customer, int percent, BigDecimal amount) {
}

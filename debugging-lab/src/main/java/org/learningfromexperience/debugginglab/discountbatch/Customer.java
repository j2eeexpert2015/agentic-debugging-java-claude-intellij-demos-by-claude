package org.learningfromexperience.debugginglab.discountbatch;

import java.math.BigDecimal;

public record Customer(String customerId, String name, String tier, int yearsActive, BigDecimal orderTotal) {
}

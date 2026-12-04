package org.learningfromexperience.debugginglab.discountbatch;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Year-end loyalty discount: a percentage by membership tier, plus a bonus for long-standing customers.
 */
public class DiscountCalculator {

    static final int LOYALTY_BONUS_PERCENT = 2;
    static final int LOYALTY_BONUS_MIN_YEARS = 5;

    public DiscountResult calculate(Customer customer) {
        int percent = tierPercent(customer.tier()) + loyaltyBonus(customer.yearsActive());
        BigDecimal amount = customer.orderTotal()
                .multiply(BigDecimal.valueOf(percent))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        return new DiscountResult(customer, percent, amount);
    }

    private int tierPercent(String tier) {
        return switch (tier.trim()) {
            case "GOLD" -> 15;
            case "SILVER" -> 10;
            case "BRONZE" -> 5;
            default -> 0;
        };
    }

    private int loyaltyBonus(int yearsActive) {
        return yearsActive >= LOYALTY_BONUS_MIN_YEARS ? LOYALTY_BONUS_PERCENT : 0;
    }
}

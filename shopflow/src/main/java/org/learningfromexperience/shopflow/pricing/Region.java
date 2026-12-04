package org.learningfromexperience.shopflow.pricing;

import java.math.BigDecimal;

/**
 * Delivery regions. Prices include regional delivery and handling, added as a percentage on top of the list price.
 */
public enum Region {

    NORTH("North", "0"),
    SOUTH("South", "3"),
    EAST("East", "0"),
    WEST("West", "5");

    private final String displayName;
    private final BigDecimal surchargePercent;

    Region(String displayName, String surchargePercent) {
        this.displayName = displayName;
        this.surchargePercent = new BigDecimal(surchargePercent);
    }

    public String getDisplayName() {
        return displayName;
    }

    public BigDecimal getSurchargePercent() {
        return surchargePercent;
    }

    public static Region fromNullable(String value) {
        return value == null || value.isBlank() ? NORTH : Region.valueOf(value.trim().toUpperCase());
    }
}

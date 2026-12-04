package org.learningfromexperience.shopflow.loyalty;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Customers earn one loyalty point for every full ₹100 of an order, multiplied during campaigns.
 */
@Component
public class LoyaltyPointsCalculator {

    private static final BigDecimal RUPEES_PER_POINT = new BigDecimal("100");

    private final CampaignService campaignService;

    public LoyaltyPointsCalculator(CampaignService campaignService) {
        this.campaignService = campaignService;
    }

    public int pointsFor(BigDecimal orderTotal) {
        int basePoints = orderTotal.divide(RUPEES_PER_POINT, 0, RoundingMode.DOWN).intValue();
        return basePoints * campaignService.pointsMultiplier();
    }
}

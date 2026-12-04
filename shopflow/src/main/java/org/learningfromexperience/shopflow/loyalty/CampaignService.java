package org.learningfromexperience.shopflow.loyalty;

import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * Marketing campaigns that change how many loyalty points an order earns, such as "double points weekend".
 */
@Service
public class CampaignService {

    private volatile String activeCampaign;
    private volatile int pointsMultiplier = 1;

    public void startCampaign(String name, int multiplier) {
        if (multiplier < 1) {
            throw new IllegalArgumentException("The points multiplier must be at least 1");
        }
        this.activeCampaign = name;
        this.pointsMultiplier = multiplier;
    }

    public void endCampaign() {
        this.activeCampaign = null;
        this.pointsMultiplier = 1;
    }

    public Optional<String> activeCampaign() {
        return Optional.ofNullable(activeCampaign);
    }

    public int pointsMultiplier() {
        return pointsMultiplier;
    }
}

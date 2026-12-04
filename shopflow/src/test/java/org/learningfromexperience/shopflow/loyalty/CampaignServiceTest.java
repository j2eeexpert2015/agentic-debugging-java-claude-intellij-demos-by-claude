package org.learningfromexperience.shopflow.loyalty;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Tag("demo-failing")
class CampaignServiceTest {

    @Autowired
    private CampaignService campaignService;

    /** Fix for lesson 7: CampaignService is a shared singleton, so every test must leave it as it found it. */
    @AfterEach
    void endCampaign() {
        campaignService.endCampaign();
    }

    @Test
    void startsDoublePointsWeekend() {
        campaignService.startCampaign("Double points weekend", 2);

        assertEquals(2, campaignService.pointsMultiplier());
        assertTrue(campaignService.activeCampaign().isPresent());
    }

    @Test
    void rejectsMultiplierBelowOne() {
        assertThrows(IllegalArgumentException.class, () -> campaignService.startCampaign("Broken", 0));
    }
}

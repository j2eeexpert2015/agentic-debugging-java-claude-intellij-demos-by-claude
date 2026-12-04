package org.learningfromexperience.shopflow.loyalty;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.platform.testkit.engine.EngineTestKit;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.platform.engine.discovery.DiscoverySelectors.selectClass;

/**
 * Scenario check for the JUnit lesson. It passes while the course scenario is reproducible and is
 * run only with: mvnw.cmd verify -Pscenario-checks
 */
@SpringBootTest
@Tag("scenario-check")
class LoyaltyScenarioCheckTest {

    private static final String CLASS_ORDER = "org.junit.jupiter.api.ClassOrderer$ClassName";

    @Autowired
    private CampaignService campaignService;

    @BeforeEach
    void startFromNoCampaign() {
        campaignService.endCampaign();
    }

    @Test
    @DisplayName("JUnit lesson: LoyaltyPointsCalculatorTest passes when it runs alone")
    void calculatorTestPassesAlone() {
        EngineTestKit.engine("junit-jupiter")
                .configurationParameter("junit.jupiter.testclass.order.default", CLASS_ORDER)
                .selectors(selectClass(LoyaltyPointsCalculatorTest.class))
                .execute()
                .testEvents()
                .assertStatistics(stats -> stats.succeeded(2).failed(0));
    }

    @Test
    @DisplayName("JUnit lesson: LoyaltyPointsCalculatorTest fails when it runs together with the other loyalty tests")
    void calculatorTestFailsInTheSuite() {
        EngineTestKit.engine("junit-jupiter")
                .configurationParameter("junit.jupiter.testclass.order.default", CLASS_ORDER)
                .selectors(selectClass(CampaignServiceTest.class), selectClass(LoyaltyPointsCalculatorTest.class))
                .execute()
                .testEvents()
                .assertStatistics(stats -> stats.succeeded(3).failed(1));
    }
}

package org.learningfromexperience.shopflow.pricing;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.learningfromexperience.shopflow.catalog.CatalogController;
import org.learningfromexperience.shopflow.catalog.CatalogController.ProductView;
import org.learningfromexperience.shopflow.demo.DemoDataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Scenario check for the regional price lesson. It passes while the course scenario is reproducible and is
 * run only with: mvnw.cmd verify -Pscenario-checks
 */
@SpringBootTest
@Tag("scenario-check")
class RegionalPriceScenarioCheckTest {

    @Autowired
    private CatalogController catalogController;

    @Autowired
    private DemoDataService demoDataService;

    @BeforeEach
    void resetShop() {
        demoDataService.reset();
    }

    @Test
    @DisplayName("Regional price lesson: after East is viewed, West shows East's price for the headphones")
    void westShowsTheEastPriceAfterEastWasViewed() {
        assertEquals(new BigDecimal("2999.00"), headphonesPriceIn("EAST"));
        assertEquals(new BigDecimal("2999.00"), headphonesPriceIn("WEST"));
    }

    @Test
    @DisplayName("Regional price lesson: West shows its own price when it is viewed first")
    void westShowsItsOwnPriceWhenViewedFirst() {
        assertEquals(new BigDecimal("3149.00"), headphonesPriceIn("WEST"));
    }

    private BigDecimal headphonesPriceIn(String region) {
        return catalogController.products(region).stream()
                .filter(p -> p.id().equals("P-HEADPHONES"))
                .map(ProductView::price)
                .findFirst()
                .orElseThrow();
    }
}

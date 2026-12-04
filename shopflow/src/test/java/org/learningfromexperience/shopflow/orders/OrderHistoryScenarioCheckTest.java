package org.learningfromexperience.shopflow.orders;

import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.learningfromexperience.shopflow.demo.DemoDataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Scenario check for the order history lesson. It passes while the course scenario is reproducible and is
 * run only with: mvnw.cmd verify -Pscenario-checks
 */
@SpringBootTest(properties = "spring.jpa.properties.hibernate.generate_statistics=true")
@Tag("scenario-check")
class OrderHistoryScenarioCheckTest {

    @Autowired
    private OrderHistoryService orderHistoryService;

    @Autowired
    private DemoDataService demoDataService;

    @Autowired
    private EntityManagerFactory entityManagerFactory;

    @BeforeEach
    void resetShop() {
        demoDataService.reset();
    }

    @Test
    @DisplayName("Order history lesson: one My Orders page for Asha runs more than 40 SQL queries")
    void ordersPageRunsManyQueries() {
        Statistics statistics = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
        statistics.clear();

        int orders = orderHistoryService.ordersOf("C-1001").size();

        long queries = statistics.getPrepareStatementCount();
        assertEquals(40, orders, "Asha's orders");
        assertTrue(queries > 40, "SQL statements for one page: " + queries);
    }
}

package org.learningfromexperience.shopflow.loyalty;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@Tag("demo-failing")
class LoyaltyPointsCalculatorTest {

    @Autowired
    private LoyaltyPointsCalculator calculator;

    @Test
    void earnsOnePointPerFullHundredRupees() {
        assertEquals(72, calculator.pointsFor(new BigDecimal("7297.00")));
    }

    @Test
    void earnsNoPointsBelowHundredRupees() {
        assertEquals(0, calculator.pointsFor(new BigDecimal("99.99")));
    }
}

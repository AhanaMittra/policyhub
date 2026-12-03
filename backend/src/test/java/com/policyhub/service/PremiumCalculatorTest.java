package com.policyhub.service;

import com.policyhub.entity.PolicyType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PremiumCalculatorTest {

    private final PremiumCalculator calculator = new PremiumCalculator();

    @ParameterizedTest(name = "{0} with sum insured {1} -> premium {2}")
    @CsvSource({
            "HEALTH, 500000,  12500.00",   // up to 5 lakh: no discount
            "HEALTH, 500001,  11875.02",   // just above 5 lakh: 5% discount
            "HEALTH, 1000000, 23750.00",
            "HEALTH, 2500000, 59375.00",   // exactly 25 lakh: still 5% discount
            "HEALTH, 3000000, 67500.00",   // above 25 lakh: 10% discount
            "LIFE,   5000000, 54000.00",
            "MOTOR,  200000,  6000.00",
            "HOME,   2500000, 19000.00",
            "TRAVEL, 50000,   750.00"
    })
    void calculatesPremiumByTypeAndSlab(PolicyType type, BigDecimal sumInsured, BigDecimal expected) {
        assertEquals(expected, calculator.calculate(type, sumInsured));
    }

    @Test
    void appliesMinimumPremium() {
        // 20,000 x 0.8% = 160, which is below the 500 minimum
        assertEquals(new BigDecimal("500.00"), calculator.calculate(PolicyType.HOME, new BigDecimal("20000")));
    }
}
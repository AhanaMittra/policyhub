package com.policyhub.service;

import com.policyhub.entity.PolicyType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class PremiumCalculator {

    static final BigDecimal MIN_PREMIUM = new BigDecimal("500.00");
    private static final BigDecimal FIVE_LAKH = new BigDecimal("500000");
    private static final BigDecimal TWENTY_FIVE_LAKH = new BigDecimal("2500000");

    public BigDecimal calculate(PolicyType type, BigDecimal sumInsured) {
        BigDecimal premium = sumInsured
                .multiply(type.getBaseRate())
                .multiply(slabFactor(sumInsured))
                .setScale(2, RoundingMode.HALF_UP);
        return premium.max(MIN_PREMIUM);
    }

    /** Bigger covers get a volume discount. */
    private BigDecimal slabFactor(BigDecimal sumInsured) {
        if (sumInsured.compareTo(FIVE_LAKH) <= 0) {
            return BigDecimal.ONE;
        }
        if (sumInsured.compareTo(TWENTY_FIVE_LAKH) <= 0) {
            return new BigDecimal("0.95");
        }
        return new BigDecimal("0.90");
    }
}
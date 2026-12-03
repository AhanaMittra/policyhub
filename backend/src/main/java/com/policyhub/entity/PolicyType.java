package com.policyhub.entity;

import java.math.BigDecimal;

public enum PolicyType {
    HEALTH("0.025", 100_000L, 10_000_000L),
    LIFE("0.012", 500_000L, 50_000_000L),
    MOTOR("0.030", 50_000L, 5_000_000L),
    HOME("0.008", 500_000L, 20_000_000L),
    TRAVEL("0.015", 50_000L, 2_000_000L);

    private final BigDecimal baseRate;
    private final BigDecimal minSumInsured;
    private final BigDecimal maxSumInsured;

    PolicyType(String baseRate, long minSumInsured, long maxSumInsured) {
        this.baseRate = new BigDecimal(baseRate);
        this.minSumInsured = BigDecimal.valueOf(minSumInsured);
        this.maxSumInsured = BigDecimal.valueOf(maxSumInsured);
    }

    public BigDecimal getBaseRate() { return baseRate; }
    public BigDecimal getMinSumInsured() { return minSumInsured; }
    public BigDecimal getMaxSumInsured() { return maxSumInsured; }
}
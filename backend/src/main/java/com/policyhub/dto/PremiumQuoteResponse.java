package com.policyhub.dto;

import com.policyhub.entity.PolicyType;

import java.math.BigDecimal;

public record PremiumQuoteResponse(PolicyType policyType, BigDecimal sumInsured, BigDecimal premium) {
}
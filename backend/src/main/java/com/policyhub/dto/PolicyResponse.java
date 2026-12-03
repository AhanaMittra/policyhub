package com.policyhub.dto;

import com.policyhub.entity.PolicyStatus;
import com.policyhub.entity.PolicyType;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public record PolicyResponse(
        Long id,
        String policyNumber,
        String holderName,
        String holderEmail,
        String holderPhone,
        PolicyType policyType,
        BigDecimal sumInsured,
        BigDecimal premium,
        LocalDate startDate,
        LocalDate endDate,
        PolicyStatus status,
        Instant createdAt,
        Instant updatedAt
) {
}
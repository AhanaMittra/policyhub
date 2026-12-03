package com.policyhub.dto;

import com.policyhub.entity.PolicyType;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PolicyRequest(
        @NotBlank(message = "Holder name is required")
        @Size(max = 100, message = "Holder name must be at most 100 characters")
        String holderName,

        @NotBlank(message = "Email is required")
        @Email(message = "Email must be valid")
        String holderEmail,

        @Pattern(regexp = "^$|^\\d{10}$", message = "Phone must be 10 digits")
        String holderPhone,

        @NotNull(message = "Policy type is required")
        PolicyType policyType,

        @NotNull(message = "Sum insured is required")
        @DecimalMin(value = "10000", message = "Sum insured must be at least 10,000")
        BigDecimal sumInsured,

        @NotNull(message = "Start date is required")
        LocalDate startDate,

        @NotNull(message = "End date is required")
        LocalDate endDate
) {
}
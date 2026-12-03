package com.policyhub.mapper;

import com.policyhub.dto.PolicyRequest;
import com.policyhub.dto.PolicyResponse;
import com.policyhub.entity.Policy;

public final class PolicyMapper {

    private PolicyMapper() {
    }

    public static Policy toEntity(PolicyRequest request) {
        Policy policy = new Policy();
        apply(request, policy);
        return policy;
    }

    /** Copies the editable fields from the request onto an entity (used by create and update). */
    public static void apply(PolicyRequest request, Policy policy) {
        policy.setHolderName(request.holderName().trim());
        policy.setHolderEmail(request.holderEmail().trim().toLowerCase());
        policy.setHolderPhone(request.holderPhone() == null || request.holderPhone().isBlank()
                ? null : request.holderPhone().trim());
        policy.setPolicyType(request.policyType());
        policy.setSumInsured(request.sumInsured());
        policy.setStartDate(request.startDate());
        policy.setEndDate(request.endDate());
    }

    public static PolicyResponse toResponse(Policy p) {
        return new PolicyResponse(
                p.getId(), p.getPolicyNumber(), p.getHolderName(), p.getHolderEmail(), p.getHolderPhone(),
                p.getPolicyType(), p.getSumInsured(), p.getPremium(), p.getStartDate(), p.getEndDate(),
                p.getStatus(), p.getCreatedAt(), p.getUpdatedAt());
    }
}
package com.policyhub.service;

import com.policyhub.dto.PageResponse;
import com.policyhub.dto.PolicyRequest;
import com.policyhub.dto.PolicyResponse;
import com.policyhub.dto.PremiumQuoteResponse;
import com.policyhub.entity.PolicyStatus;
import com.policyhub.entity.PolicyType;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;

public interface PolicyService {
    PolicyResponse create(PolicyRequest request);

    PolicyResponse getById(Long id);

    PageResponse<PolicyResponse> search(String q, PolicyType type, PolicyStatus status, Pageable pageable);

    PolicyResponse update(Long id, PolicyRequest request);

    PolicyResponse cancel(Long id);

    void delete(Long id);

    PremiumQuoteResponse quote(PolicyType type, BigDecimal sumInsured);
}
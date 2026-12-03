package com.policyhub.service;

import com.policyhub.dto.PageResponse;
import com.policyhub.dto.PolicyRequest;
import com.policyhub.dto.PolicyResponse;
import com.policyhub.dto.PremiumQuoteResponse;
import com.policyhub.entity.Policy;
import com.policyhub.entity.PolicyStatus;
import com.policyhub.entity.PolicyType;
import com.policyhub.exception.InvalidPolicyException;
import com.policyhub.exception.PolicyNotFoundException;
import com.policyhub.exception.PolicyStateException;
import com.policyhub.mapper.PolicyMapper;
import com.policyhub.repository.PolicyRepository;
import com.policyhub.spec.PolicySpecifications;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Year;

@Service
@RequiredArgsConstructor
@Transactional
public class PolicyServiceImpl implements PolicyService {

    private final PolicyRepository repository;
    private final PremiumCalculator premiumCalculator;

    @Override
    public PolicyResponse create(PolicyRequest request) {
        validateBusinessRules(request);
        Policy policy = PolicyMapper.toEntity(request);
        policy.setPremium(premiumCalculator.calculate(request.policyType(), request.sumInsured()));
        policy.setStatus(PolicyStatus.ACTIVE);

        Policy saved = repository.save(policy);
        // Policy number is derived from the generated id, e.g. PH-2026-000042.
        // The entity is managed, so this change is written at commit.
        saved.setPolicyNumber(String.format("PH-%d-%06d", Year.now().getValue(), saved.getId()));
        return PolicyMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public PolicyResponse getById(Long id) {
        return PolicyMapper.toResponse(findOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<PolicyResponse> search(String q, PolicyType type, PolicyStatus status, Pageable pageable) {
        Page<Policy> page = repository.findAll(PolicySpecifications.search(q, type, status), pageable);
        return new PageResponse<>(
                page.getContent().stream().map(PolicyMapper::toResponse).toList(),
                page.getNumber(), page.getSize(), page.getTotalElements(), page.getTotalPages());
    }

    @Override
    public PolicyResponse update(Long id, PolicyRequest request) {
        Policy policy = findOrThrow(id);
        if (policy.getStatus() == PolicyStatus.CANCELLED) {
            throw new PolicyStateException("Cancelled policies cannot be edited");
        }
        validateBusinessRules(request);
        PolicyMapper.apply(request, policy);
        policy.setPremium(premiumCalculator.calculate(request.policyType(), request.sumInsured()));
        return PolicyMapper.toResponse(policy);
    }

    @Override
    public PolicyResponse cancel(Long id) {
        Policy policy = findOrThrow(id);
        if (policy.getStatus() == PolicyStatus.CANCELLED) {
            throw new PolicyStateException("Policy " + policy.getPolicyNumber() + " is already cancelled");
        }
        policy.setStatus(PolicyStatus.CANCELLED);
        return PolicyMapper.toResponse(policy);
    }

    @Override
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new PolicyNotFoundException(id);
        }
        repository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public PremiumQuoteResponse quote(PolicyType type, BigDecimal sumInsured) {
        if (sumInsured == null || sumInsured.signum() <= 0) {
            throw new InvalidPolicyException("Sum insured must be greater than zero");
        }
        return new PremiumQuoteResponse(type, sumInsured, premiumCalculator.calculate(type, sumInsured));
    }

    private Policy findOrThrow(Long id) {
        return repository.findById(id).orElseThrow(() -> new PolicyNotFoundException(id));
    }

    /** Rules that need more than one field, so they live here rather than in bean validation. */
    private void validateBusinessRules(PolicyRequest request) {
        if (!request.endDate().isAfter(request.startDate())) {
            throw new InvalidPolicyException("End date must be after start date");
        }
        PolicyType type = request.policyType();
        if (request.sumInsured().compareTo(type.getMinSumInsured()) < 0
                || request.sumInsured().compareTo(type.getMaxSumInsured()) > 0) {
            throw new InvalidPolicyException(String.format("Sum insured for %s must be between %s and %s",
                    type, type.getMinSumInsured().toPlainString(), type.getMaxSumInsured().toPlainString()));
        }
    }
}
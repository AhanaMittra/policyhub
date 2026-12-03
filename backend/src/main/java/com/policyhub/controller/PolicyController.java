package com.policyhub.controller;

import com.policyhub.dto.PageResponse;
import com.policyhub.dto.PolicyRequest;
import com.policyhub.dto.PolicyResponse;
import com.policyhub.dto.PremiumQuoteResponse;
import com.policyhub.entity.PolicyStatus;
import com.policyhub.entity.PolicyType;
import com.policyhub.service.PolicyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.net.URI;

@RestController
@RequestMapping("/api/policies")
@RequiredArgsConstructor
public class PolicyController {

    private final PolicyService policyService;

    @PostMapping
    public ResponseEntity<PolicyResponse> create(@Valid @RequestBody PolicyRequest request) {
        PolicyResponse created = policyService.create(request);
        return ResponseEntity.created(URI.create("/api/policies/" + created.id())).body(created);
    }

    @GetMapping
    public PageResponse<PolicyResponse> search(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) PolicyType type,
            @RequestParam(required = false) PolicyStatus status,
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return policyService.search(q, type, status, pageable);
    }

    @GetMapping("/premium-quote")
    public PremiumQuoteResponse quote(@RequestParam PolicyType type, @RequestParam BigDecimal sumInsured) {
        return policyService.quote(type, sumInsured);
    }

    @GetMapping("/{id}")
    public PolicyResponse getById(@PathVariable Long id) {
        return policyService.getById(id);
    }

    @PutMapping("/{id}")
    public PolicyResponse update(@PathVariable Long id, @Valid @RequestBody PolicyRequest request) {
        return policyService.update(id, request);
    }

    @PatchMapping("/{id}/cancel")
    public PolicyResponse cancel(@PathVariable Long id) {
        return policyService.cancel(id);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        policyService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
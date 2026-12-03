package com.policyhub.service;

import com.policyhub.dto.PageResponse;
import com.policyhub.dto.PolicyRequest;
import com.policyhub.dto.PolicyResponse;
import com.policyhub.entity.Policy;
import com.policyhub.entity.PolicyStatus;
import com.policyhub.entity.PolicyType;
import com.policyhub.exception.InvalidPolicyException;
import com.policyhub.exception.PolicyNotFoundException;
import com.policyhub.exception.PolicyStateException;
import com.policyhub.repository.PolicyRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PolicyServiceImplTest {

    @Mock
    private PolicyRepository repository;

    @Mock
    private PremiumCalculator premiumCalculator;

    @InjectMocks
    private PolicyServiceImpl service;

    private static final LocalDate START = LocalDate.of(2026, 1, 1);

    private PolicyRequest request(PolicyType type, String sumInsured, LocalDate start, LocalDate end) {
        return new PolicyRequest("Ravi Kumar", "ravi@example.com", "9876543210",
                type, new BigDecimal(sumInsured), start, end);
    }

    private PolicyRequest validRequest() {
        return request(PolicyType.HEALTH, "500000", START, START.plusYears(1));
    }

    private Policy existingPolicy(PolicyStatus status) {
        Policy p = new Policy();
        p.setId(1L);
        p.setPolicyNumber("PH-2026-000001");
        p.setHolderName("Ravi Kumar");
        p.setHolderEmail("ravi@example.com");
        p.setPolicyType(PolicyType.HEALTH);
        p.setSumInsured(new BigDecimal("500000"));
        p.setPremium(new BigDecimal("12500.00"));
        p.setStartDate(START);
        p.setEndDate(START.plusYears(1));
        p.setStatus(status);
        return p;
    }

    @Test
    void create_calculatesPremium_setsActive_andGeneratesPolicyNumber() {
        when(premiumCalculator.calculate(PolicyType.HEALTH, new BigDecimal("500000")))
                .thenReturn(new BigDecimal("12500.00"));
        when(repository.save(any(Policy.class))).thenAnswer(inv -> {
            Policy p = inv.getArgument(0);
            p.setId(42L);
            return p;
        });

        PolicyResponse response = service.create(validRequest());

        assertEquals(new BigDecimal("12500.00"), response.premium());
        assertEquals(PolicyStatus.ACTIVE, response.status());
        assertTrue(response.policyNumber().matches("PH-\\d{4}-000042"));
        verify(repository).save(any(Policy.class));
    }

    @Test
    void create_rejectsEndDateBeforeStartDate() {
        PolicyRequest bad = request(PolicyType.HEALTH, "500000", START, START.minusDays(1));

        InvalidPolicyException ex = assertThrows(InvalidPolicyException.class, () -> service.create(bad));

        assertEquals("End date must be after start date", ex.getMessage());
        verify(repository, never()).save(any());
    }

    @Test
    void create_rejectsSumInsuredOutsideTypeLimits() {
        PolicyRequest bad = request(PolicyType.TRAVEL, "5000000", START, START.plusDays(30));

        assertThrows(InvalidPolicyException.class, () -> service.create(bad));

        verifyNoInteractions(repository, premiumCalculator);
    }

    @Test
    void getById_throwsWhenPolicyMissing() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(PolicyNotFoundException.class, () -> service.getById(99L));
    }

    @Test
    void update_recalculatesPremiumWhenSumInsuredChanges() {
        when(repository.findById(1L)).thenReturn(Optional.of(existingPolicy(PolicyStatus.ACTIVE)));
        when(premiumCalculator.calculate(PolicyType.HEALTH, new BigDecimal("1000000")))
                .thenReturn(new BigDecimal("23750.00"));

        PolicyResponse response = service.update(1L,
                request(PolicyType.HEALTH, "1000000", START, START.plusYears(1)));

        assertEquals(new BigDecimal("1000000"), response.sumInsured());
        assertEquals(new BigDecimal("23750.00"), response.premium());
        assertEquals("PH-2026-000001", response.policyNumber());
    }

    @Test
    void update_rejectsCancelledPolicy() {
        when(repository.findById(1L)).thenReturn(Optional.of(existingPolicy(PolicyStatus.CANCELLED)));

        assertThrows(PolicyStateException.class, () -> service.update(1L, validRequest()));

        verifyNoInteractions(premiumCalculator);
    }

    @Test
    void cancel_setsStatusToCancelled() {
        when(repository.findById(1L)).thenReturn(Optional.of(existingPolicy(PolicyStatus.ACTIVE)));

        PolicyResponse response = service.cancel(1L);

        assertEquals(PolicyStatus.CANCELLED, response.status());
    }

    @Test
    void cancel_throwsWhenAlreadyCancelled() {
        when(repository.findById(1L)).thenReturn(Optional.of(existingPolicy(PolicyStatus.CANCELLED)));

        assertThrows(PolicyStateException.class, () -> service.cancel(1L));
    }

    @Test
    void delete_throwsWhenPolicyMissing() {
        when(repository.existsById(5L)).thenReturn(false);

        assertThrows(PolicyNotFoundException.class, () -> service.delete(5L));

        verify(repository, never()).deleteById(any());
    }

    @Test
    void delete_removesExistingPolicy() {
        when(repository.existsById(1L)).thenReturn(true);

        service.delete(1L);

        verify(repository).deleteById(1L);
    }

    @Test
    @SuppressWarnings("unchecked")
    void search_mapsRepositoryPageToResponse() {
        Pageable pageable = PageRequest.of(0, 10);
        when(repository.findAll(any(Specification.class), eq(pageable)))
                .thenReturn(new PageImpl<>(List.of(existingPolicy(PolicyStatus.ACTIVE)), pageable, 1));

        PageResponse<PolicyResponse> result = service.search("ravi", PolicyType.HEALTH, null, pageable);

        assertEquals(1, result.totalElements());
        assertEquals(1, result.content().size());
        assertEquals("PH-2026-000001", result.content().get(0).policyNumber());
    }
}
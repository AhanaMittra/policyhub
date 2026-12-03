package com.policyhub.config;

import com.policyhub.dto.PolicyRequest;
import com.policyhub.entity.PolicyType;
import com.policyhub.repository.PolicyRepository;
import com.policyhub.service.PolicyService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final PolicyRepository repository;
    private final PolicyService policyService;

    @Override
    public void run(String... args) {
        if (repository.count() > 0) {
            return;
        }
        LocalDate today = LocalDate.now();
        policyService.create(new PolicyRequest("Ravi Kumar", "ravi.kumar@example.com", "9876543210",
                PolicyType.HEALTH, new BigDecimal("500000"), today, today.plusYears(1)));
        policyService.create(new PolicyRequest("Priya Sharma", "priya.sharma@example.com", "9123456780",
                PolicyType.LIFE, new BigDecimal("5000000"), today, today.plusYears(20)));
        policyService.create(new PolicyRequest("Arjun Mehta", "arjun.mehta@example.com", null,
                PolicyType.MOTOR, new BigDecimal("800000"), today, today.plusYears(1)));
        policyService.create(new PolicyRequest("Sneha Iyer", "sneha.iyer@example.com", "9988776655",
                PolicyType.TRAVEL, new BigDecimal("100000"), today, today.plusDays(30)));
    }
}
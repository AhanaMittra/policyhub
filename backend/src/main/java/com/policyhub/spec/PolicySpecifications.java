package com.policyhub.spec;

import com.policyhub.entity.Policy;
import com.policyhub.entity.PolicyStatus;
import com.policyhub.entity.PolicyType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public final class PolicySpecifications {

    private PolicySpecifications() {
    }

    /** Free-text search on policy number / holder name, plus optional type and status filters. */
    public static Specification<Policy> search(String q, PolicyType type, PolicyStatus status) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (q != null && !q.isBlank()) {
                String like = "%" + q.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("policyNumber")), like),
                        cb.like(cb.lower(root.get("holderName")), like)));
            }
            if (type != null) {
                predicates.add(cb.equal(root.get("policyType"), type));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
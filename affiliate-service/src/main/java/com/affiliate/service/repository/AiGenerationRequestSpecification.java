package com.affiliate.service.repository;

import com.affiliate.service.entity.AiContentType;
import com.affiliate.service.entity.AiGenerationRequest;
import com.affiliate.service.entity.AiGenerationStatus;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class AiGenerationRequestSpecification {

    private AiGenerationRequestSpecification() {
    }

    public static Specification<AiGenerationRequest> withFilters(AiGenerationStatus status, AiContentType contentType,
                                                                   UUID providerId, Instant startDate, Instant endDate) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (contentType != null) {
                predicates.add(cb.equal(root.get("contentType"), contentType));
            }
            if (providerId != null) {
                predicates.add(cb.equal(root.get("aiProvider").get("id"), providerId));
            }
            if (startDate != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), startDate));
            }
            if (endDate != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("createdAt"), endDate));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}

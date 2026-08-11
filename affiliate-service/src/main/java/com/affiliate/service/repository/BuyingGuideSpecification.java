package com.affiliate.service.repository;

import com.affiliate.service.dto.request.BuyingGuideSearchRequest;
import com.affiliate.service.entity.BuyingGuide;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public final class BuyingGuideSpecification {

    private BuyingGuideSpecification() {
    }

    public static Specification<BuyingGuide> fromCriteria(BuyingGuideSearchRequest criteria) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (criteria.keyword() != null && !criteria.keyword().isBlank()) {
                String pattern = "%" + criteria.keyword().trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("title")), pattern),
                        cb.like(cb.lower(root.get("excerpt")), pattern),
                        cb.like(cb.lower(root.get("content")), pattern)
                ));
            }
            if (criteria.categoryId() != null) {
                predicates.add(cb.equal(root.get("category").get("id"), criteria.categoryId()));
            }
            if (criteria.tagId() != null) {
                predicates.add(cb.equal(root.join("tags").get("id"), criteria.tagId()));
            }
            if (criteria.authorId() != null) {
                predicates.add(cb.equal(root.get("author").get("id"), criteria.authorId()));
            }
            if (criteria.status() != null) {
                predicates.add(cb.equal(root.get("status"), criteria.status()));
            }
            if (criteria.featured() != null) {
                predicates.add(cb.equal(root.get("featured"), criteria.featured()));
            }
            if (criteria.aiGenerated() != null) {
                predicates.add(cb.equal(root.get("aiGenerated"), criteria.aiGenerated()));
            }

            // Joining the tags collection can produce duplicate rows for the
            // same guide - keep results distinct.
            query.distinct(true);
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}

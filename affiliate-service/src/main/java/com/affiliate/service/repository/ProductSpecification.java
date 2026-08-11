package com.affiliate.service.repository;

import com.affiliate.service.dto.request.ProductSearchRequest;
import com.affiliate.service.entity.Product;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public final class ProductSpecification {

    private ProductSpecification() {
    }

    // Soft-deleted products are already excluded from every query by
    // Product's @SQLRestriction, so no "not deleted" predicate is needed here.
    public static Specification<Product> fromCriteria(ProductSearchRequest criteria) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (criteria.keyword() != null && !criteria.keyword().isBlank()) {
                String pattern = "%" + criteria.keyword().trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("name")), pattern),
                        cb.like(cb.lower(root.get("description")), pattern),
                        cb.like(cb.lower(root.get("sku")), pattern)
                ));
            }
            if (criteria.categoryId() != null) {
                predicates.add(cb.equal(root.get("category").get("id"), criteria.categoryId()));
            }
            if (criteria.brandId() != null) {
                predicates.add(cb.equal(root.get("brand").get("id"), criteria.brandId()));
            }
            if (criteria.active() != null) {
                predicates.add(cb.equal(root.get("active"), criteria.active()));
            }
            if (criteria.featured() != null) {
                predicates.add(cb.equal(root.get("featured"), criteria.featured()));
            }
            if (criteria.published() != null) {
                predicates.add(cb.equal(root.get("published"), criteria.published()));
            }
            if (criteria.minPrice() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("price"), criteria.minPrice()));
            }
            if (criteria.maxPrice() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("price"), criteria.maxPrice()));
            }
            if (criteria.minRating() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("rating"), criteria.minRating()));
            }
            if (Boolean.TRUE.equals(criteria.hasDiscount())) {
                predicates.add(cb.and(
                        cb.isNotNull(root.get("discountPrice")),
                        cb.lessThan(root.get("discountPrice"), root.get("price"))
                ));
            }
            if (criteria.bestSeller() != null) {
                predicates.add(cb.equal(root.get("bestSeller"), criteria.bestSeller()));
            }
            if (criteria.trending() != null) {
                predicates.add(cb.equal(root.get("trending"), criteria.trending()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}

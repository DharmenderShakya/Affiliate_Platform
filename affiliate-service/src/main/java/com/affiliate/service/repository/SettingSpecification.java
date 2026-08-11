package com.affiliate.service.repository;

import com.affiliate.service.dto.request.SettingSearchRequest;
import com.affiliate.service.entity.ApplicationSetting;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public final class SettingSpecification {

    private SettingSpecification() {
    }

    public static Specification<ApplicationSetting> fromCriteria(SettingSearchRequest criteria) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (criteria.keyword() != null && !criteria.keyword().isBlank()) {
                String pattern = "%" + criteria.keyword().trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("settingKey")), pattern),
                        cb.like(cb.lower(root.get("settingLabel")), pattern)
                ));
            }
            if (criteria.settingGroupId() != null) {
                predicates.add(cb.equal(root.get("settingGroup").get("id"), criteria.settingGroupId()));
            }
            if (criteria.settingType() != null) {
                predicates.add(cb.equal(root.get("settingType"), criteria.settingType()));
            }
            if (criteria.active() != null) {
                predicates.add(cb.equal(root.get("active"), criteria.active()));
            }
            if (criteria.required() != null) {
                predicates.add(cb.equal(root.get("required"), criteria.required()));
            }
            if (criteria.encrypted() != null) {
                predicates.add(cb.equal(root.get("encrypted"), criteria.encrypted()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}

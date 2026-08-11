package com.affiliate.service.repository;

import com.affiliate.service.entity.ComparisonAttribute;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ComparisonAttributeRepository extends JpaRepository<ComparisonAttribute, UUID> {

    List<ComparisonAttribute> findByComparisonIdOrderByDisplayOrderAsc(UUID comparisonId);

    void deleteByComparisonId(UUID comparisonId);
}

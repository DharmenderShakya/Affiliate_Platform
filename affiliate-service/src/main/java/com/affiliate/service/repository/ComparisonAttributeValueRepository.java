package com.affiliate.service.repository;

import com.affiliate.service.entity.ComparisonAttributeValue;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ComparisonAttributeValueRepository extends JpaRepository<ComparisonAttributeValue, UUID> {

    List<ComparisonAttributeValue> findByComparisonAttribute_Comparison_Id(UUID comparisonId);

    Optional<ComparisonAttributeValue> findByComparisonAttributeIdAndComparisonProductId(UUID comparisonAttributeId, UUID comparisonProductId);

    void deleteByComparisonAttributeId(UUID comparisonAttributeId);

    void deleteByComparisonProductId(UUID comparisonProductId);
}

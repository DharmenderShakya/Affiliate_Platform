package com.affiliate.service.repository;

import com.affiliate.service.entity.ComparisonProduct;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ComparisonProductRepository extends JpaRepository<ComparisonProduct, UUID> {

    List<ComparisonProduct> findByComparisonIdOrderByDisplayOrderAsc(UUID comparisonId);

    List<ComparisonProduct> findByProductIdOrderByDisplayOrderAsc(UUID productId);

    List<ComparisonProduct> findByProductIdInOrderByDisplayOrderAsc(List<UUID> productIds);

    boolean existsByComparisonIdAndProductId(UUID comparisonId, UUID productId);
}

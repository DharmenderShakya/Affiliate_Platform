package com.affiliate.service.repository;

import com.affiliate.service.entity.ProductRatingBreakdown;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ProductRatingBreakdownRepository extends JpaRepository<ProductRatingBreakdown, UUID> {

    List<ProductRatingBreakdown> findByProductIdOrderByDisplayOrderAsc(UUID productId);
}

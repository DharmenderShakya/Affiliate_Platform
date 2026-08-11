package com.affiliate.service.repository;

import com.affiliate.service.entity.ProductExpertReview;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ProductExpertReviewRepository extends JpaRepository<ProductExpertReview, UUID> {

    Optional<ProductExpertReview> findByProductId(UUID productId);
}

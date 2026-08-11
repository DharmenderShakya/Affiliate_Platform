package com.affiliate.service.repository;

import com.affiliate.service.entity.ProductReview;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ProductReviewRepository extends JpaRepository<ProductReview, UUID> {

    List<ProductReview> findByProductIdOrderByCreatedAtDesc(UUID productId);

    Page<ProductReview> findByProductIdAndActiveTrue(UUID productId, Pageable pageable);
}

package com.affiliate.service.repository;

import com.affiliate.service.entity.BrandReview;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface BrandReviewRepository extends JpaRepository<BrandReview, UUID> {

    List<BrandReview> findByBrandIdOrderByCreatedAtDesc(UUID brandId);

    Page<BrandReview> findByBrandIdAndActiveTrue(UUID brandId, Pageable pageable);
}

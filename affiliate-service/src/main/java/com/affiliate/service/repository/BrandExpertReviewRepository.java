package com.affiliate.service.repository;

import com.affiliate.service.entity.BrandExpertReview;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface BrandExpertReviewRepository extends JpaRepository<BrandExpertReview, UUID> {

    Optional<BrandExpertReview> findByBrandId(UUID brandId);
}

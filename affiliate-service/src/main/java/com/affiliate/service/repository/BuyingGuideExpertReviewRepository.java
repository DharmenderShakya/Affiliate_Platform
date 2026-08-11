package com.affiliate.service.repository;

import com.affiliate.service.entity.BuyingGuideExpertReview;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface BuyingGuideExpertReviewRepository extends JpaRepository<BuyingGuideExpertReview, UUID> {

    Optional<BuyingGuideExpertReview> findByBuyingGuideId(UUID buyingGuideId);
}

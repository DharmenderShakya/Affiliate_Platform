package com.affiliate.service.repository;

import com.affiliate.service.entity.BuyingGuide;
import com.affiliate.service.entity.BuyingGuideStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BuyingGuideRepository extends JpaRepository<BuyingGuide, UUID>, JpaSpecificationExecutor<BuyingGuide> {

    Optional<BuyingGuide> findBySlug(String slug);

    boolean existsBySlug(String slug);

    long countByStatus(BuyingGuideStatus status);

    long countByAiGeneratedTrue();

    List<BuyingGuide> findByStatusAndScheduledPublishAtLessThanEqual(BuyingGuideStatus status, Instant instant);

    List<BuyingGuide> findByStatusAndCategoryIdAndIdNot(BuyingGuideStatus status, UUID categoryId, UUID excludeId);

    Page<BuyingGuide> findByStatusAndCategoryIdOrderByPublishedAtDesc(BuyingGuideStatus status, UUID categoryId, Pageable pageable);

    List<BuyingGuide> findByStatusAndTagsIdAndIdNot(BuyingGuideStatus status, UUID tagId, UUID excludeId);

    Page<BuyingGuide> findByStatusOrderByViewCountDesc(BuyingGuideStatus status, Pageable pageable);

    Page<BuyingGuide> findByStatusAndFeaturedTrueOrderByPublishedAtDesc(BuyingGuideStatus status, Pageable pageable);
}

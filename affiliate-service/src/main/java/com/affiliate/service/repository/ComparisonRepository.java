package com.affiliate.service.repository;

import com.affiliate.service.entity.Comparison;
import com.affiliate.service.entity.ComparisonStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ComparisonRepository extends JpaRepository<Comparison, UUID>, JpaSpecificationExecutor<Comparison> {

    Optional<Comparison> findBySlug(String slug);

    boolean existsBySlug(String slug);

    List<Comparison> findByStatusAndScheduledPublishAtLessThanEqual(ComparisonStatus status, Instant instant);

    List<Comparison> findByStatusAndCategoryIdAndIdNot(ComparisonStatus status, UUID categoryId, UUID excludeId);

    Page<Comparison> findByStatusAndCategoryIdOrderByPublishedAtDesc(ComparisonStatus status, UUID categoryId, Pageable pageable);

    List<Comparison> findByStatusAndTagsIdAndIdNot(ComparisonStatus status, UUID tagId, UUID excludeId);

    Page<Comparison> findByStatusOrderByViewCountDesc(ComparisonStatus status, Pageable pageable);

    Page<Comparison> findByStatusAndFeaturedTrueOrderByPublishedAtDesc(ComparisonStatus status, Pageable pageable);
}

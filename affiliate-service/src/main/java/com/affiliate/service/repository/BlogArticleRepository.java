package com.affiliate.service.repository;

import com.affiliate.service.entity.BlogArticle;
import com.affiliate.service.entity.BlogArticleStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BlogArticleRepository extends JpaRepository<BlogArticle, UUID>, JpaSpecificationExecutor<BlogArticle> {

    Optional<BlogArticle> findBySlug(String slug);

    boolean existsBySlug(String slug);

    long countByStatus(BlogArticleStatus status);

    long countByAiGeneratedTrue();

    List<BlogArticle> findByStatusAndScheduledPublishAtLessThanEqual(BlogArticleStatus status, Instant instant);

    List<BlogArticle> findByStatusAndCategoryIdAndIdNot(BlogArticleStatus status, UUID categoryId, UUID excludeId);

    Page<BlogArticle> findByStatusAndCategoryIdOrderByPublishedAtDesc(BlogArticleStatus status, UUID categoryId, Pageable pageable);

    // Category-overlap proxy for "brand blogs" - BlogArticle has no direct
    // product/brand relation, so this matches on the categories the
    // brand's own products belong to (see StoreBrandDetailServiceImpl).
    List<BlogArticle> findByStatusAndCategoryIdInOrderByPublishedAtDesc(BlogArticleStatus status, List<UUID> categoryIds);

    List<BlogArticle> findByStatusAndTagsIdAndIdNot(BlogArticleStatus status, UUID tagId, UUID excludeId);

    Page<BlogArticle> findByStatusOrderByViewCountDesc(BlogArticleStatus status, Pageable pageable);

    Page<BlogArticle> findByStatusAndFeaturedTrueOrderByPublishedAtDesc(BlogArticleStatus status, Pageable pageable);

    @Query("select a.category.id as categoryId, a.category.name as categoryName, a.category.slug as categorySlug, "
            + "count(a) as articleCount from BlogArticle a where a.category is not null and a.status = :status "
            + "group by a.category.id, a.category.name, a.category.slug")
    List<CategoryArticleCountProjection> countGroupedByCategory(@Param("status") BlogArticleStatus status);

    @Query("select t.id as tagId, t.name as tagName, t.slug as tagSlug, count(a) as articleCount "
            + "from BlogArticle a join a.tags t where a.status = :status "
            + "group by t.id, t.name, t.slug")
    List<TagArticleCountProjection> countGroupedByTag(@Param("status") BlogArticleStatus status);

    interface CategoryArticleCountProjection {
        UUID getCategoryId();

        String getCategoryName();

        String getCategorySlug();

        long getArticleCount();
    }

    interface TagArticleCountProjection {
        UUID getTagId();

        String getTagName();

        String getTagSlug();

        long getArticleCount();
    }
}

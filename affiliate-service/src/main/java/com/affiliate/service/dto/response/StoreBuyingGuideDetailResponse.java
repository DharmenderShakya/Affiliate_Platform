package com.affiliate.service.dto.response;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** Payload for GET /store/buying-guides/{slug} - the whole guide detail page in one call. */
public record StoreBuyingGuideDetailResponse(
        UUID id,
        String title,
        String slug,
        String excerpt,
        String content,
        String featuredImageUrl,
        UUID categoryId,
        String categoryName,
        String categorySlug,
        String authorName,
        List<TagResponse> tags,
        List<BuyingGuideSectionResponse> sections,
        List<BuyingGuideProductView> products,
        List<BuyingGuideFaqResponse> faqs,
        BuyingGuideExpertReviewResponse expertReview,
        List<ProductResponse> relatedProducts,
        List<StoreCategorySummary> relatedCategories,
        Instant publishedAt,
        Instant updatedAt,
        int readingTimeMinutes,
        long viewCount
) {
}

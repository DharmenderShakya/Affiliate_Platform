package com.affiliate.service.dto.response;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** Payload for GET /store/comparisons/{slug} - the whole comparison detail page in one call. */
public record StoreComparisonDetailResponse(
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
        List<ComparisonSectionResponse> sections,
        List<ComparisonProductView> products,
        List<ComparisonAttributeResponse> attributes,
        ComparisonWinnerResponse winner,
        List<ComparisonFaqResponse> faqs,
        List<ProductResponse> relatedProducts,
        List<StoreCategorySummary> relatedCategories,
        Instant publishedAt,
        Instant updatedAt,
        int readingTimeMinutes,
        long viewCount
) {
}

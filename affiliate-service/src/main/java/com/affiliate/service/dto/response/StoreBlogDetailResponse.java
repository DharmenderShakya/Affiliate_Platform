package com.affiliate.service.dto.response;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** Payload for GET /store/blogs/{slug} - the whole blog article detail page in one call. */
public record StoreBlogDetailResponse(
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
        List<BlogFaqResponse> faqs,
        List<ProductResponse> relatedProducts,
        List<StoreCategorySummary> relatedCategories,
        Instant publishedAt,
        Instant updatedAt,
        int readingTimeMinutes,
        long viewCount
) {
}

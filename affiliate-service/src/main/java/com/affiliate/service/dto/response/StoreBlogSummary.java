package com.affiliate.service.dto.response;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** Payload for GET /store/blogs - the listing card shape. */
public record StoreBlogSummary(
        UUID id,
        String title,
        String slug,
        String excerpt,
        String featuredImageUrl,
        UUID categoryId,
        String categoryName,
        String categorySlug,
        String authorName,
        Instant publishedAt,
        Instant updatedAt,
        int readingTimeMinutes,
        List<TagResponse> tags,
        boolean featured
) {
}

package com.affiliate.service.dto.response;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/** Payload for GET /store/buying-guides - the listing card shape. rating is computed at read time (average of recommended products' ratings), not stored. */
public record StoreBuyingGuideSummary(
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
        int productCount,
        BigDecimal rating,
        boolean featured
) {
}

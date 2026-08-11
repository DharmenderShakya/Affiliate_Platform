package com.affiliate.service.dto.response;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** Payload for GET /store/comparisons - the listing card shape. rating is computed at read time (average of compared products' ratings), not stored. */
public record StoreComparisonSummary(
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
        List<StoreComparisonProductBrief> products,
        BigDecimal rating,
        boolean featured
) {
}

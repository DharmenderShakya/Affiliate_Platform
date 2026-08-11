package com.affiliate.service.dto.response;

import java.time.Instant;
import java.util.UUID;

/**
 * Shared preview shape for the storefront home page's editorial sections
 * (latest blogs, buying guides, comparisons) - these three content types
 * are structurally identical (title/slug/excerpt/image/publishedAt), so one
 * projection covers all three rather than three near-duplicate records.
 */
public record StoreContentSummary(
        UUID id,
        String title,
        String slug,
        String excerpt,
        String imageUrl,
        Instant publishedAt
) {
}

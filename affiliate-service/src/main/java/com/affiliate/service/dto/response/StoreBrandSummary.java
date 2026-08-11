package com.affiliate.service.dto.response;

import java.util.UUID;

/** Brand projection for the storefront "Popular Brands" home section - adds a live product count. */
public record StoreBrandSummary(
        UUID id,
        String name,
        String slug,
        String logoUrl,
        long productCount
) {
}

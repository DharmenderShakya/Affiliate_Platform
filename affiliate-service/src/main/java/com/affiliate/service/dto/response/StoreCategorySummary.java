package com.affiliate.service.dto.response;

import java.util.UUID;

/**
 * Category projection for storefront use (home sections, product listing
 * filters) - adds a live product count. parentId lets the frontend build a
 * Category / Sub-Category filter hierarchy from one flat list.
 */
public record StoreCategorySummary(
        UUID id,
        String name,
        String slug,
        String imageUrl,
        UUID parentId,
        long productCount
) {
}

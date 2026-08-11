package com.affiliate.service.dto.response;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record ProductResponse(
        UUID id,
        String name,
        String slug,
        String shortDescription,
        String description,
        String sku,
        BigDecimal price,
        BigDecimal discountPrice,
        int discountPercent,
        String affiliateUrl,
        String affiliateStoreName,
        String imageUrl,
        UUID categoryId,
        String categoryName,
        UUID brandId,
        String brandName,
        BigDecimal rating,
        int reviewCount,
        int displayOrder,
        boolean active,
        boolean featured,
        boolean bestSeller,
        boolean trending,
        boolean published,
        Instant createdAt,
        Instant updatedAt
) {
}

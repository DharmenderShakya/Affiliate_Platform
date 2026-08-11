package com.affiliate.service.dto.response;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record BrandResponse(
        UUID id,
        String name,
        String slug,
        String description,
        String logoUrl,
        String bannerUrl,
        String websiteUrl,
        String country,
        Integer foundedYear,
        String headquarters,
        BigDecimal rating,
        int reviewCount,
        int displayOrder,
        boolean active,
        Instant createdAt,
        Instant updatedAt
) {
}

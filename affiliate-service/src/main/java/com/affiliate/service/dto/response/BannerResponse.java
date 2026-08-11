package com.affiliate.service.dto.response;

import java.time.Instant;
import java.util.UUID;

public record BannerResponse(
        UUID id,
        String title,
        String subtitle,
        String imageUrl,
        String ctaText,
        String ctaLink,
        int displayOrder,
        boolean active,
        Instant createdAt,
        Instant updatedAt
) {
}

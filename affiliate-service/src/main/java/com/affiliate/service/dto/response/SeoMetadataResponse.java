package com.affiliate.service.dto.response;

import com.affiliate.service.entity.SeoEntityType;

import java.time.Instant;
import java.util.UUID;

public record SeoMetadataResponse(
        UUID id,
        SeoEntityType entityType,
        UUID entityId,
        String urlPath,
        String metaTitle,
        String metaDescription,
        String metaKeywords,
        String canonicalUrl,
        boolean robotsIndex,
        boolean robotsFollow,
        String ogTitle,
        String ogDescription,
        String ogImageUrl,
        String twitterTitle,
        String twitterDescription,
        String twitterImageUrl,
        Instant createdAt,
        Instant updatedAt
) {
}

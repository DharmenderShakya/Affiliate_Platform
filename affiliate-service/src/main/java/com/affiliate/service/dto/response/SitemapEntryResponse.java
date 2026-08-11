package com.affiliate.service.dto.response;

import com.affiliate.service.entity.ChangeFrequency;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record SitemapEntryResponse(
        UUID id,
        String urlPath,
        BigDecimal priority,
        ChangeFrequency changeFrequency,
        boolean active,
        Instant createdAt,
        Instant updatedAt
) {
}

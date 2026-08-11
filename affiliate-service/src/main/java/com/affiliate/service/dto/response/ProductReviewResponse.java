package com.affiliate.service.dto.response;

import java.time.Instant;
import java.util.UUID;

public record ProductReviewResponse(
        UUID id,
        String reviewerName,
        int rating,
        String title,
        String body,
        boolean active,
        Instant createdAt
) {
}

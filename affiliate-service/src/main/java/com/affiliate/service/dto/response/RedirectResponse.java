package com.affiliate.service.dto.response;

import com.affiliate.service.entity.RedirectType;

import java.time.Instant;
import java.util.UUID;

public record RedirectResponse(
        UUID id,
        String sourcePath,
        String targetPath,
        RedirectType redirectType,
        boolean active,
        long hitCount,
        Instant createdAt,
        Instant updatedAt
) {
}

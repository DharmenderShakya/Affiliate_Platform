package com.affiliate.service.dto.response;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record CategoryResponse(
        UUID id,
        String name,
        String slug,
        String description,
        String imageUrl,
        UUID parentId,
        String parentName,
        int displayOrder,
        boolean active,
        Instant createdAt,
        Instant updatedAt,
        List<CategoryResponse> children
) {
}

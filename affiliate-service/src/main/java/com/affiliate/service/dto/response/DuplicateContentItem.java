package com.affiliate.service.dto.response;

import com.affiliate.service.entity.SeoEntityType;

import java.util.UUID;

public record DuplicateContentItem(
        SeoEntityType entityType,
        UUID entityId,
        String label,
        String urlPath
) {
}

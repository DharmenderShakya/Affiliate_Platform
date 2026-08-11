package com.affiliate.service.dto.request;

import com.affiliate.service.entity.ComparisonStatus;

import java.util.UUID;

public record ComparisonSearchRequest(
        String keyword,
        UUID categoryId,
        UUID tagId,
        UUID authorId,
        ComparisonStatus status,
        Boolean featured,
        Boolean aiGenerated
) {
}

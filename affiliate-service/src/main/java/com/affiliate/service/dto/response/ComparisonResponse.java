package com.affiliate.service.dto.response;

import com.affiliate.service.entity.ComparisonStatus;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record ComparisonResponse(
        UUID id,
        String title,
        String slug,
        String excerpt,
        String content,
        String featuredImageUrl,
        UUID categoryId,
        String categoryName,
        UUID authorId,
        String authorName,
        List<TagResponse> tags,
        List<ComparisonProductResponse> products,
        List<ComparisonAttributeResponse> attributes,
        UUID winnerProductId,
        String winnerProductName,
        ComparisonStatus status,
        Instant publishedAt,
        Instant scheduledPublishAt,
        boolean featured,
        boolean aiGenerated,
        long viewCount,
        int readingTimeMinutes,
        Instant createdAt,
        Instant updatedAt
) {
}

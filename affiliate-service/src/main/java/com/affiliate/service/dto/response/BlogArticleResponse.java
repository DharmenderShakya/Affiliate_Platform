package com.affiliate.service.dto.response;

import com.affiliate.service.entity.BlogArticleStatus;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record BlogArticleResponse(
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
        BlogArticleStatus status,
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

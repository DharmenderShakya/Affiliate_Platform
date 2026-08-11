package com.affiliate.service.dto.request;

import com.affiliate.service.entity.BlogArticleStatus;

import java.util.UUID;

public record BlogArticleSearchRequest(
        String keyword,
        UUID categoryId,
        UUID tagId,
        UUID authorId,
        BlogArticleStatus status,
        Boolean featured,
        Boolean aiGenerated
) {
}

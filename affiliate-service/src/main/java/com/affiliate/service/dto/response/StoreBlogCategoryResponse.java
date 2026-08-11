package com.affiliate.service.dto.response;

import org.springframework.data.domain.Page;

import java.util.List;
import java.util.UUID;

/** Payload for GET /store/blogs/category/{slug}. */
public record StoreBlogCategoryResponse(
        UUID id,
        String name,
        String slug,
        String description,
        String imageUrl,
        long blogCount,
        Page<StoreBlogSummary> blogs,
        List<StoreCategorySummary> relatedCategories
) {
}

package com.affiliate.service.dto.response;

import org.springframework.data.domain.Page;

import java.util.List;
import java.util.UUID;

/** Payload for GET /store/blogs/tag/{slug}. */
public record StoreBlogTagResponse(
        UUID id,
        String name,
        String slug,
        String description,
        long blogCount,
        Page<StoreBlogSummary> blogs,
        List<BlogTagSummary> relatedTags
) {
}

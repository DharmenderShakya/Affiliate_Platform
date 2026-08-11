package com.affiliate.service.dto.response;

import com.affiliate.service.entity.CategoryPageSectionType;

import java.util.UUID;

/** Admin (raw, unresolved) view of a configured section - see CategoryPageSectionView for the public, data-resolved shape. */
public record CategoryPageSectionResponse(
        UUID id,
        UUID categoryId,
        CategoryPageSectionType sectionType,
        int displayOrder,
        String title,
        String subtitle,
        String imageUrl,
        String ctaText,
        String ctaLink,
        String content,
        Integer itemLimit,
        boolean active
) {
}

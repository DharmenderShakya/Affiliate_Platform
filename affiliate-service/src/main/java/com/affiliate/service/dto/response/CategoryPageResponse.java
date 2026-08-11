package com.affiliate.service.dto.response;

import java.util.List;
import java.util.UUID;

/** Payload for GET /category-pages/slug/{slug} - the whole dynamically-composed category page. */
public record CategoryPageResponse(
        UUID categoryId,
        String categoryName,
        String categorySlug,
        String categoryDescription,
        String categoryImageUrl,
        List<CategoryPageSectionView> sections
) {
}

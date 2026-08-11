package com.affiliate.service.dto.response;

import java.math.BigDecimal;
import java.util.List;

/** Payload for GET /store/category/{slug}/filters - scopes the filter sidebar to what this category actually has. */
public record CategoryFiltersResponse(
        List<StoreBrandSummary> brands,
        BigDecimal minPrice,
        BigDecimal maxPrice,
        List<StoreCategorySummary> subCategories
) {
}

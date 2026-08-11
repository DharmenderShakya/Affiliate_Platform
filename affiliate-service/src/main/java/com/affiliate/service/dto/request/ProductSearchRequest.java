package com.affiliate.service.dto.request;

import java.math.BigDecimal;
import java.util.UUID;

public record ProductSearchRequest(
        String keyword,
        UUID categoryId,
        UUID brandId,
        Boolean active,
        Boolean featured,
        Boolean published,
        BigDecimal minPrice,
        BigDecimal maxPrice,
        BigDecimal minRating,
        Boolean hasDiscount,
        Boolean bestSeller,
        Boolean trending
) {
}

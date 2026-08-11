package com.affiliate.service.dto.response;

import com.affiliate.service.entity.ComparisonProductBadge;

import java.math.BigDecimal;
import java.util.UUID;

public record ComparisonProductResponse(
        UUID id,
        UUID productId,
        String productName,
        String productSlug,
        String productImageUrl,
        BigDecimal productPrice,
        int displayOrder,
        String highlightLabel,
        String note,
        ComparisonProductBadge badge,
        BigDecimal overallScore,
        BigDecimal performanceScore,
        BigDecimal comfortScore,
        BigDecimal durabilityScore,
        BigDecimal designScore,
        BigDecimal valueScore
) {
}

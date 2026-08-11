package com.affiliate.service.dto.response;

import com.affiliate.service.entity.ComparisonProductBadge;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * Public, storefront-ready view of one compared product - combines the
 * comparison-specific fields (highlightLabel, note, badge, the six scores)
 * with the product's own full commerce data and its independently-managed
 * pros/cons, so the frontend needs exactly one object per column/row.
 */
public record ComparisonProductView(
        UUID id,
        int displayOrder,
        String highlightLabel,
        String note,
        ComparisonProductBadge badge,
        BigDecimal overallScore,
        BigDecimal performanceScore,
        BigDecimal comfortScore,
        BigDecimal durabilityScore,
        BigDecimal designScore,
        BigDecimal valueScore,
        ProductResponse product,
        List<ProductProsConsResponse> prosAndCons
) {
}

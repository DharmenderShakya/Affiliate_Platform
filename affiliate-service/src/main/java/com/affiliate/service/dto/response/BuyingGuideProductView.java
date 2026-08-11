package com.affiliate.service.dto.response;

import com.affiliate.service.entity.BuyingGuideProductBadge;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * Public, storefront-ready view of one recommended product - combines the
 * guide-specific recommendation fields (rank via displayOrder, badge,
 * editorScore, bestFor, keyFeature, note) with the product's own full
 * commerce data (price, discount, rating, affiliate link) and its
 * independently-managed pros/cons, so the frontend needs exactly one object
 * per card/row.
 */
public record BuyingGuideProductView(
        UUID id,
        int displayOrder,
        String recommendationLabel,
        String note,
        BuyingGuideProductBadge badge,
        BigDecimal editorScore,
        String bestFor,
        String keyFeature,
        ProductResponse product,
        List<ProductProsConsResponse> prosAndCons
) {
}

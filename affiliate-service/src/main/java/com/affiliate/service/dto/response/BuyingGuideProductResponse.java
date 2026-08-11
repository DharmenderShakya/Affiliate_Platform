package com.affiliate.service.dto.response;

import com.affiliate.service.entity.BuyingGuideProductBadge;

import java.math.BigDecimal;
import java.util.UUID;

public record BuyingGuideProductResponse(
        UUID id,
        UUID productId,
        String productName,
        String productSlug,
        String productImageUrl,
        int displayOrder,
        String recommendationLabel,
        String note,
        BuyingGuideProductBadge badge,
        BigDecimal editorScore,
        String bestFor,
        String keyFeature
) {
}

package com.affiliate.service.dto.request;

import com.affiliate.service.entity.BuyingGuideProductBadge;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.UUID;

public record BuyingGuideProductRequest(
        @NotNull UUID productId,
        Integer displayOrder,
        @Size(max = 150) String recommendationLabel,
        @Size(max = 2000) String note,
        BuyingGuideProductBadge badge,
        @DecimalMin("0.0") @DecimalMax("10.0") BigDecimal editorScore,
        @Size(max = 150) String bestFor,
        @Size(max = 300) String keyFeature
) {
}

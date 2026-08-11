package com.affiliate.service.dto.request;

import com.affiliate.service.entity.ComparisonProductBadge;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.UUID;

public record ComparisonProductRequest(
        @NotNull UUID productId,
        Integer displayOrder,
        @Size(max = 150) String highlightLabel,
        @Size(max = 2000) String note,
        ComparisonProductBadge badge,
        @DecimalMin("0.0") @DecimalMax("10.0") BigDecimal overallScore,
        @DecimalMin("0.0") @DecimalMax("10.0") BigDecimal performanceScore,
        @DecimalMin("0.0") @DecimalMax("10.0") BigDecimal comfortScore,
        @DecimalMin("0.0") @DecimalMax("10.0") BigDecimal durabilityScore,
        @DecimalMin("0.0") @DecimalMax("10.0") BigDecimal designScore,
        @DecimalMin("0.0") @DecimalMax("10.0") BigDecimal valueScore
) {
}

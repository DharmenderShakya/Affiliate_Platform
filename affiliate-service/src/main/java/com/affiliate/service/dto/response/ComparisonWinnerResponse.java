package com.affiliate.service.dto.response;

import java.math.BigDecimal;
import java.util.UUID;

public record ComparisonWinnerResponse(
        UUID comparisonProductId,
        UUID productId,
        String productName,
        BigDecimal rating,
        BigDecimal price,
        String reason
) {
}

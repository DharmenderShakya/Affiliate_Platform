package com.affiliate.service.dto.response;

import java.math.BigDecimal;
import java.util.UUID;

public record ProductRatingBreakdownResponse(
        UUID id,
        String category,
        BigDecimal score,
        int displayOrder
) {
}

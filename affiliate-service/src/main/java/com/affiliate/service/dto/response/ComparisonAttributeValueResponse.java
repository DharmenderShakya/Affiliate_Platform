package com.affiliate.service.dto.response;

import java.util.UUID;

public record ComparisonAttributeValueResponse(
        UUID id,
        UUID comparisonProductId,
        String value
) {
}

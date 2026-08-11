package com.affiliate.service.dto.response;

import java.util.List;
import java.util.UUID;

public record ComparisonAttributeResponse(
        UUID id,
        UUID comparisonId,
        String name,
        int displayOrder,
        List<ComparisonAttributeValueResponse> values
) {
}

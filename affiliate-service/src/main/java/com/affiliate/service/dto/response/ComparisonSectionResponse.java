package com.affiliate.service.dto.response;

import java.util.UUID;

public record ComparisonSectionResponse(
        UUID id,
        UUID comparisonId,
        String title,
        String content,
        int displayOrder
) {
}

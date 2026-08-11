package com.affiliate.service.dto.response;

import java.util.UUID;

public record ComparisonFaqResponse(
        UUID id,
        String question,
        String answer,
        int displayOrder
) {
}

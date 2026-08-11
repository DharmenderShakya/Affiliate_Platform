package com.affiliate.service.dto.response;

import java.util.UUID;

public record BuyingGuideFaqResponse(
        UUID id,
        String question,
        String answer,
        int displayOrder
) {
}

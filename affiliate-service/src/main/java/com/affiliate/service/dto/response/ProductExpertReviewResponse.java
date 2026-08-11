package com.affiliate.service.dto.response;

import java.util.UUID;

public record ProductExpertReviewResponse(
        UUID id,
        String overview,
        String performance,
        String comfort,
        String design,
        String buildQuality,
        String whoShouldBuy,
        String whoShouldAvoid,
        String finalVerdict
) {
}

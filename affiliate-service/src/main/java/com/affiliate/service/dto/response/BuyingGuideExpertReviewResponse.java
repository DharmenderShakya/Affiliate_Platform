package com.affiliate.service.dto.response;

import java.util.UUID;

public record BuyingGuideExpertReviewResponse(
        UUID id,
        String overview,
        String performance,
        String comfort,
        String durability,
        String value,
        String whoShouldBuy,
        String whoShouldAvoid,
        String finalVerdict
) {
}

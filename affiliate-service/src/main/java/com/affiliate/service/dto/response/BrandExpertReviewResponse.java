package com.affiliate.service.dto.response;

import java.util.UUID;

public record BrandExpertReviewResponse(
        UUID id,
        String overview,
        String productQuality,
        String customerService,
        String reputation,
        String valueForMoney,
        String whoShouldBuy,
        String whoShouldAvoid,
        String finalVerdict
) {
}

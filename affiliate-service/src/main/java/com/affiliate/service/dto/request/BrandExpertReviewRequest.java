package com.affiliate.service.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record BrandExpertReviewRequest(
        @NotBlank @Size(max = 4000) String overview,
        @Size(max = 4000) String productQuality,
        @Size(max = 4000) String customerService,
        @Size(max = 4000) String reputation,
        @Size(max = 4000) String valueForMoney,
        @Size(max = 2000) String whoShouldBuy,
        @Size(max = 2000) String whoShouldAvoid,
        @NotBlank @Size(max = 2000) String finalVerdict
) {
}

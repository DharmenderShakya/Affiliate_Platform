package com.affiliate.service.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record BuyingGuideExpertReviewRequest(
        @NotBlank @Size(max = 4000) String overview,
        @Size(max = 4000) String performance,
        @Size(max = 4000) String comfort,
        @Size(max = 4000) String durability,
        @Size(max = 4000) String value,
        @Size(max = 2000) String whoShouldBuy,
        @Size(max = 2000) String whoShouldAvoid,
        @NotBlank @Size(max = 2000) String finalVerdict
) {
}

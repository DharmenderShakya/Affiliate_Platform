package com.affiliate.service.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ProductExpertReviewRequest(
        @NotBlank @Size(max = 4000) String overview,
        @Size(max = 4000) String performance,
        @Size(max = 4000) String comfort,
        @Size(max = 4000) String design,
        @Size(max = 4000) String buildQuality,
        @Size(max = 2000) String whoShouldBuy,
        @Size(max = 2000) String whoShouldAvoid,
        @NotBlank @Size(max = 2000) String finalVerdict
) {
}

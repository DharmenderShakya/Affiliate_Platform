package com.affiliate.service.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ProductReviewRequest(
        @NotBlank @Size(max = 150) String reviewerName,
        @NotNull @Min(1) @Max(5) Integer rating,
        @Size(max = 200) String title,
        @NotBlank @Size(max = 4000) String body,
        Boolean active
) {
}

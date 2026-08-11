package com.affiliate.service.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ComparisonSectionRequest(
        @NotBlank @Size(max = 250) String title,
        @NotBlank String content,
        Integer displayOrder
) {
}

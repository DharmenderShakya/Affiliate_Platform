package com.affiliate.service.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ComparisonAttributeRequest(
        @NotBlank @Size(max = 150) String name,
        Integer displayOrder
) {
}

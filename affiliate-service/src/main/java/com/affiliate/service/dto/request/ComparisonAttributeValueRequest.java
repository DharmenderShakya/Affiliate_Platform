package com.affiliate.service.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record ComparisonAttributeValueRequest(
        @NotNull UUID comparisonProductId,
        @NotBlank @Size(max = 500) String value
) {
}

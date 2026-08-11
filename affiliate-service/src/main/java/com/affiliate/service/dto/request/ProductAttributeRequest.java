package com.affiliate.service.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ProductAttributeRequest(
        @NotBlank @Size(max = 150) String name,
        @NotBlank @Size(max = 500) String value,
        Integer displayOrder
) {
}

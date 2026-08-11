package com.affiliate.service.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record BlogFaqRequest(
        @NotBlank @Size(max = 500) String question,
        @NotBlank @Size(max = 2000) String answer,
        Integer displayOrder
) {
}

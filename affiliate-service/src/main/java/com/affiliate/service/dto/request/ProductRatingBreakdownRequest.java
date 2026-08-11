package com.affiliate.service.dto.request;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record ProductRatingBreakdownRequest(
        @NotBlank @Size(max = 100) String category,
        @NotNull @DecimalMin("0.0") @DecimalMax("5.0") BigDecimal score,
        Integer displayOrder
) {
}

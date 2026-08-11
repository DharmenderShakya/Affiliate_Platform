package com.affiliate.service.dto.request;

import com.affiliate.service.entity.AiProviderType;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record AiProviderRequest(
        @NotBlank @Size(max = 100) String name,
        @NotNull AiProviderType provider,
        @NotBlank @Size(max = 100) String model,
        @NotBlank @Size(max = 500) String apiKey,
        @Min(1) @Max(32000) Integer maxTokens,
        @DecimalMin("0.0") @DecimalMax("2.0") BigDecimal temperature,
        Boolean defaultProvider,
        Boolean active
) {
}

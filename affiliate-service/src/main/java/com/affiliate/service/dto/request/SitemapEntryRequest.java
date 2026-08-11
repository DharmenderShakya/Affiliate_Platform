package com.affiliate.service.dto.request;

import com.affiliate.service.entity.ChangeFrequency;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record SitemapEntryRequest(
        @NotBlank @Size(max = 500) String urlPath,
        @DecimalMin("0.0") @DecimalMax("1.0") BigDecimal priority,
        ChangeFrequency changeFrequency,
        Boolean active
) {
}

package com.affiliate.service.dto.request;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

import java.math.BigDecimal;

public record BrandRequest(
        @NotBlank @Size(max = 150) String name,
        @Size(max = 180) String slug,
        @Size(max = 1000) String description,
        @URL @Size(max = 500) String logoUrl,
        @URL @Size(max = 500) String bannerUrl,
        @URL @Size(max = 500) String websiteUrl,
        @Size(max = 100) String country,
        Integer foundedYear,
        @Size(max = 255) String headquarters,
        @DecimalMin("0.0") @DecimalMax("5.0") BigDecimal rating,
        @Min(0) Integer reviewCount,
        Integer displayOrder,
        Boolean active
) {
}

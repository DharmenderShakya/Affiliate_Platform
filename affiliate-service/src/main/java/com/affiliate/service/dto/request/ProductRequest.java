package com.affiliate.service.dto.request;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

import java.math.BigDecimal;
import java.util.UUID;

public record ProductRequest(
        @NotBlank @Size(max = 200) String name,
        @Size(max = 220) String slug,
        @Size(max = 500) String shortDescription,
        @Size(max = 2000) String description,
        @Size(max = 100) String sku,
        @NotNull @DecimalMin("0.0") @Digits(integer = 10, fraction = 2) BigDecimal price,
        @DecimalMin("0.0") @Digits(integer = 10, fraction = 2) BigDecimal discountPrice,
        @NotBlank @URL @Size(max = 1000) String affiliateUrl,
        @URL @Size(max = 500) String imageUrl,
        UUID categoryId,
        UUID brandId,
        @DecimalMin("0.0") @DecimalMax("5.0") BigDecimal rating,
        @Min(0) Integer reviewCount,
        Integer displayOrder,
        Boolean active,
        Boolean featured,
        Boolean bestSeller,
        Boolean trending
) {
}

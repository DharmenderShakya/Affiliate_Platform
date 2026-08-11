package com.affiliate.service.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

public record BannerRequest(
        @NotBlank @Size(max = 150) String title,
        @Size(max = 500) String subtitle,
        @NotBlank @URL @Size(max = 500) String imageUrl,
        @Size(max = 60) String ctaText,
        @Size(max = 500) String ctaLink,
        Integer displayOrder,
        Boolean active
) {
}

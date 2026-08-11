package com.affiliate.service.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

public record ProductImageRequest(
        @NotBlank @URL @Size(max = 500) String imageUrl,
        @Size(max = 255) String altText,
        Integer displayOrder,
        Boolean primary
) {
}

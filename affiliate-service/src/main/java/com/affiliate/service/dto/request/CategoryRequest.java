package com.affiliate.service.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record CategoryRequest(
        @NotBlank @Size(max = 150) String name,
        @Size(max = 180) String slug,
        @Size(max = 1000) String description,
        @Size(max = 500) String imageUrl,
        UUID parentId,
        Integer displayOrder,
        Boolean active
) {
}

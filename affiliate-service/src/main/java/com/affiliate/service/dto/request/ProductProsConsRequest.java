package com.affiliate.service.dto.request;

import com.affiliate.service.entity.ProsConsType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ProductProsConsRequest(
        @NotNull ProsConsType type,
        @NotBlank @Size(max = 500) String text,
        Integer displayOrder
) {
}

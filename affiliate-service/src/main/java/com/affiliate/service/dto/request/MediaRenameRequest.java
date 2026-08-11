package com.affiliate.service.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record MediaRenameRequest(
        @NotBlank @Size(max = 255) String originalFileName
) {
}

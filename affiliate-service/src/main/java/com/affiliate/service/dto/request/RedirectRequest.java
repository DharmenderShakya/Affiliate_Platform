package com.affiliate.service.dto.request;

import com.affiliate.service.entity.RedirectType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RedirectRequest(
        @NotBlank @Size(max = 500) String sourcePath,
        @NotBlank @Size(max = 500) String targetPath,
        RedirectType redirectType,
        Boolean active
) {
}

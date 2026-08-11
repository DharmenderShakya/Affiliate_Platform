package com.affiliate.service.dto.request;

import com.affiliate.service.entity.AiContentType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record AiGenerateContentRequest(
        @NotNull AiContentType contentType,
        UUID referenceId,
        @NotBlank @Size(max = 4000) String prompt,
        UUID aiProviderId
) {
}

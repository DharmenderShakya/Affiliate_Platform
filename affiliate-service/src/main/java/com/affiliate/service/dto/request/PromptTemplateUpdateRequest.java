package com.affiliate.service.dto.request;

import com.affiliate.service.entity.AiContentType;
import com.affiliate.service.entity.AiProviderType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record PromptTemplateUpdateRequest(
        @NotBlank @Size(max = 150) String name,
        @NotNull AiContentType contentType,
        AiProviderType providerType,
        @Size(max = 1000) String description,
        Boolean active,
        Boolean defaultTemplate
) {
}

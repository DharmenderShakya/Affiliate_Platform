package com.affiliate.service.dto.response;

import com.affiliate.service.entity.AiContentType;
import com.affiliate.service.entity.AiProviderType;

import java.time.Instant;
import java.util.UUID;

public record PromptTemplateResponse(
        UUID id,
        String name,
        AiContentType contentType,
        AiProviderType providerType,
        String description,
        int currentVersionNumber,
        boolean active,
        boolean defaultTemplate,
        Instant createdAt,
        Instant updatedAt
) {
}

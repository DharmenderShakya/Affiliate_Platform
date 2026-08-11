package com.affiliate.service.dto.response;

import com.affiliate.service.entity.AiProviderType;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record AiProviderResponse(
        UUID id,
        String name,
        AiProviderType provider,
        String model,
        String maskedApiKey,
        int maxTokens,
        BigDecimal temperature,
        boolean defaultProvider,
        boolean active,
        Instant createdAt,
        Instant updatedAt
) {
}

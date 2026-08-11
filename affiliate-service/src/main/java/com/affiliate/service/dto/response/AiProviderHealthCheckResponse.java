package com.affiliate.service.dto.response;

import com.affiliate.service.entity.AiProviderType;

import java.time.Instant;
import java.util.UUID;

public record AiProviderHealthCheckResponse(
        UUID providerId,
        String providerName,
        AiProviderType providerType,
        boolean healthy,
        long responseTimeMs,
        String errorMessage,
        Instant checkedAt
) {
}

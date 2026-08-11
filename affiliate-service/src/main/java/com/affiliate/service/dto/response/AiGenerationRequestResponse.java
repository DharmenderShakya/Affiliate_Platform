package com.affiliate.service.dto.response;

import com.affiliate.service.entity.AiContentType;
import com.affiliate.service.entity.AiGenerationStatus;

import java.time.Instant;
import java.util.UUID;

public record AiGenerationRequestResponse(
        UUID id,
        UUID aiProviderId,
        String aiProviderName,
        AiContentType contentType,
        UUID referenceId,
        String prompt,
        String generatedContent,
        AiGenerationStatus status,
        String errorMessage,
        Integer tokensUsed,
        int retryCount,
        UUID requestedById,
        String requestedByName,
        Instant createdAt,
        Instant updatedAt
) {
}

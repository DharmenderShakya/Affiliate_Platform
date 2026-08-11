package com.affiliate.service.dto.response;

public record SeoAiOptimizationResponse(
        AiGenerationRequestResponse generation,
        boolean applied,
        SeoMetadataResponse metadata
) {
}

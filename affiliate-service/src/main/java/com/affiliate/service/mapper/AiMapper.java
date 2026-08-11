package com.affiliate.service.mapper;

import com.affiliate.service.dto.response.AiGenerationRequestResponse;
import com.affiliate.service.dto.response.AiProviderResponse;
import com.affiliate.service.entity.AiGenerationRequest;
import com.affiliate.service.entity.AiProvider;
import com.affiliate.service.entity.User;
import org.springframework.stereotype.Component;

@Component
public class AiMapper {

    public AiProviderResponse toResponse(AiProvider provider) {
        return new AiProviderResponse(
                provider.getId(),
                provider.getName(),
                provider.getProvider(),
                provider.getModel(),
                maskApiKey(provider.getApiKey()),
                provider.getMaxTokens(),
                provider.getTemperature(),
                provider.isDefaultProvider(),
                provider.isActive(),
                provider.getCreatedAt(),
                provider.getUpdatedAt()
        );
    }

    public AiGenerationRequestResponse toResponse(AiGenerationRequest request) {
        AiProvider provider = request.getAiProvider();
        User requestedBy = request.getRequestedBy();

        return new AiGenerationRequestResponse(
                request.getId(),
                provider != null ? provider.getId() : null,
                provider != null ? provider.getName() : null,
                request.getContentType(),
                request.getReferenceId(),
                request.getPrompt(),
                request.getGeneratedContent(),
                request.getStatus(),
                request.getErrorMessage(),
                request.getTokensUsed(),
                request.getRetryCount(),
                requestedBy != null ? requestedBy.getId() : null,
                requestedBy != null ? requestedBy.getFirstName() + " " + requestedBy.getLastName() : null,
                request.getCreatedAt(),
                request.getUpdatedAt()
        );
    }

    // Shows only the last 4 characters - the raw key must never round-trip
    // back to a client once stored.
    private String maskApiKey(String apiKey) {
        if (apiKey == null || apiKey.length() <= 4) {
            return "****";
        }
        return "*".repeat(apiKey.length() - 4) + apiKey.substring(apiKey.length() - 4);
    }
}

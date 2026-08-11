package com.affiliate.service.dto.response;

import java.util.UUID;

public record AiProviderUsage(UUID providerId, String providerName, long requestCount, long tokensUsed) {
}

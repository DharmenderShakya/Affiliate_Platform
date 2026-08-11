package com.affiliate.service.dto.response;

import java.util.List;

public record TokenUsageReportResponse(
        long totalRequests,
        long totalTokensUsed,
        double averageTokensPerRequest,
        List<AiProviderUsage> byProvider,
        List<AiContentTypeUsage> byContentType
) {
}

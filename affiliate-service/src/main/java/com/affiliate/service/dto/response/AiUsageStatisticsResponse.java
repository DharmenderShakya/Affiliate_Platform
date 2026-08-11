package com.affiliate.service.dto.response;

import java.util.List;

public record AiUsageStatisticsResponse(
        long totalRequests,
        long completedRequests,
        long failedRequests,
        long pendingRequests,
        long processingRequests,
        long totalTokensUsed,
        double successRatePercent,
        List<AiContentTypeUsage> requestsByContentType,
        List<AiProviderUsage> requestsByProvider
) {
}

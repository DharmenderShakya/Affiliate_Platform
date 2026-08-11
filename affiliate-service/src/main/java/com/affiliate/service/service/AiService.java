package com.affiliate.service.service;

import com.affiliate.service.dto.request.AiGenerateContentRequest;
import com.affiliate.service.dto.request.AiProviderRequest;
import com.affiliate.service.dto.request.TokenUsageReportRequest;
import com.affiliate.service.dto.response.AiGenerationRequestResponse;
import com.affiliate.service.dto.response.AiProviderHealthCheckResponse;
import com.affiliate.service.dto.response.AiProviderResponse;
import com.affiliate.service.dto.response.AiUsageStatisticsResponse;
import com.affiliate.service.dto.response.TokenUsageReportResponse;
import com.affiliate.service.entity.AiContentType;
import com.affiliate.service.entity.AiGenerationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface AiService {

    AiProviderResponse createProvider(AiProviderRequest request);

    AiProviderResponse updateProvider(UUID id, AiProviderRequest request);

    void deleteProvider(UUID id);

    AiProviderResponse getProvider(UUID id);

    List<AiProviderResponse> getAllProviders();

    AiGenerationRequestResponse generateContent(AiGenerateContentRequest request, UUID requestedByUserId);

    AiGenerationRequestResponse getGenerationRequest(UUID id);

    List<AiGenerationRequestResponse> getGenerationRequestsByReference(UUID referenceId);

    Page<AiGenerationRequestResponse> getGenerationHistory(AiGenerationStatus status, AiContentType contentType,
                                                            UUID providerId, Instant startDate, Instant endDate,
                                                            Pageable pageable);

    AiUsageStatisticsResponse getUsageStatistics();

    TokenUsageReportResponse getTokenUsageReport(TokenUsageReportRequest request);

    Page<AiGenerationRequestResponse> getErrorLogs(Pageable pageable);

    Page<AiGenerationRequestResponse> getRetryQueue(Pageable pageable);

    AiGenerationRequestResponse retryGeneration(UUID id);

    AiProviderHealthCheckResponse checkProviderHealth(UUID providerId);

    List<AiProviderHealthCheckResponse> checkAllProvidersHealth();
}

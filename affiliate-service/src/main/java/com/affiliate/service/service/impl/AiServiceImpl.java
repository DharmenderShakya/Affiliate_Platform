package com.affiliate.service.service.impl;

import com.affiliate.service.dto.request.AiGenerateContentRequest;
import com.affiliate.service.dto.request.AiProviderRequest;
import com.affiliate.service.dto.request.TokenUsageReportRequest;
import com.affiliate.service.dto.response.AiContentTypeUsage;
import com.affiliate.service.dto.response.AiGenerationRequestResponse;
import com.affiliate.service.dto.response.AiProviderHealthCheckResponse;
import com.affiliate.service.dto.response.AiProviderResponse;
import com.affiliate.service.dto.response.AiProviderUsage;
import com.affiliate.service.dto.response.AiUsageStatisticsResponse;
import com.affiliate.service.dto.response.TokenUsageReportResponse;
import com.affiliate.service.entity.AiContentType;
import com.affiliate.service.entity.AiGenerationRequest;
import com.affiliate.service.entity.AiGenerationStatus;
import com.affiliate.service.entity.AiProvider;
import com.affiliate.service.entity.User;
import com.affiliate.service.exception.AiGenerationRequestNotFoundException;
import com.affiliate.service.exception.AiProviderAlreadyExistsException;
import com.affiliate.service.exception.AiProviderException;
import com.affiliate.service.exception.AiProviderNotFoundException;
import com.affiliate.service.exception.InvalidRetryStateException;
import com.affiliate.service.exception.MaxRetryAttemptsExceededException;
import com.affiliate.service.exception.NoDefaultAiProviderException;
import com.affiliate.service.exception.UserNotFoundException;
import com.affiliate.service.mapper.AiMapper;
import com.affiliate.service.repository.AiGenerationRequestRepository;
import com.affiliate.service.repository.AiGenerationRequestSpecification;
import com.affiliate.service.repository.AiProviderRepository;
import com.affiliate.service.repository.UserRepository;
import com.affiliate.service.service.AiCompletionProvider;
import com.affiliate.service.service.AiCompletionResult;
import com.affiliate.service.service.AiService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class AiServiceImpl implements AiService {

    private static final BigDecimal DEFAULT_TEMPERATURE = new BigDecimal("0.7");
    private static final int DEFAULT_MAX_TOKENS = 2048;
    private static final int MAX_RETRY_ATTEMPTS = 3;
    private static final String HEALTH_CHECK_PROMPT = "Respond with the single word: OK";

    private final AiProviderRepository aiProviderRepository;
    private final AiGenerationRequestRepository aiGenerationRequestRepository;
    private final UserRepository userRepository;
    private final AiCompletionProviderFactory providerFactory;
    private final AiMapper aiMapper;

    @Override
    public AiProviderResponse createProvider(AiProviderRequest request) {
        if (aiProviderRepository.existsByName(request.name())) {
            throw new AiProviderAlreadyExistsException(request.name());
        }

        boolean makeDefault = Boolean.TRUE.equals(request.defaultProvider());
        if (makeDefault) {
            clearExistingDefault();
        }

        AiProvider provider = AiProvider.builder()
                .name(request.name().trim())
                .provider(request.provider())
                .model(request.model().trim())
                .apiKey(request.apiKey().trim())
                .maxTokens(request.maxTokens() != null ? request.maxTokens() : DEFAULT_MAX_TOKENS)
                .temperature(request.temperature() != null ? request.temperature() : DEFAULT_TEMPERATURE)
                .defaultProvider(makeDefault)
                .active(request.active() != null ? request.active() : true)
                .build();

        return aiMapper.toResponse(aiProviderRepository.save(provider));
    }

    @Override
    public AiProviderResponse updateProvider(UUID id, AiProviderRequest request) {
        AiProvider provider = findProviderOrThrow(id);

        if (!provider.getName().equalsIgnoreCase(request.name()) && aiProviderRepository.existsByName(request.name())) {
            throw new AiProviderAlreadyExistsException(request.name());
        }

        boolean makeDefault = Boolean.TRUE.equals(request.defaultProvider());
        if (makeDefault && !provider.isDefaultProvider()) {
            clearExistingDefault();
        }

        provider.setName(request.name().trim());
        provider.setProvider(request.provider());
        provider.setModel(request.model().trim());
        provider.setApiKey(request.apiKey().trim());
        if (request.maxTokens() != null) {
            provider.setMaxTokens(request.maxTokens());
        }
        if (request.temperature() != null) {
            provider.setTemperature(request.temperature());
        }
        provider.setDefaultProvider(makeDefault);
        if (request.active() != null) {
            provider.setActive(request.active());
        }

        return aiMapper.toResponse(aiProviderRepository.save(provider));
    }

    @Override
    public void deleteProvider(UUID id) {
        aiProviderRepository.delete(findProviderOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public AiProviderResponse getProvider(UUID id) {
        return aiMapper.toResponse(findProviderOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<AiProviderResponse> getAllProviders() {
        return aiProviderRepository.findAll().stream()
                .map(aiMapper::toResponse)
                .toList();
    }

    @Override
    public AiGenerationRequestResponse generateContent(AiGenerateContentRequest request, UUID requestedByUserId) {
        AiProvider provider = resolveProvider(request.aiProviderId());
        User requestedBy = requestedByUserId != null ? findUserOrThrow(requestedByUserId) : null;

        AiGenerationRequest generationRequest = AiGenerationRequest.builder()
                .aiProvider(provider)
                .contentType(request.contentType())
                .referenceId(request.referenceId())
                .prompt(request.prompt())
                .status(AiGenerationStatus.PROCESSING)
                .requestedBy(requestedBy)
                .build();
        generationRequest = aiGenerationRequestRepository.save(generationRequest);

        attemptGeneration(generationRequest, provider);

        return aiMapper.toResponse(aiGenerationRequestRepository.save(generationRequest));
    }

    @Override
    @Transactional(readOnly = true)
    public AiGenerationRequestResponse getGenerationRequest(UUID id) {
        return aiMapper.toResponse(findGenerationRequestOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<AiGenerationRequestResponse> getGenerationRequestsByReference(UUID referenceId) {
        return aiGenerationRequestRepository.findByReferenceIdOrderByCreatedAtDesc(referenceId).stream()
                .map(aiMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AiGenerationRequestResponse> getGenerationHistory(AiGenerationStatus status, AiContentType contentType,
                                                                    UUID providerId, Instant startDate, Instant endDate,
                                                                    Pageable pageable) {
        Specification<AiGenerationRequest> spec =
                AiGenerationRequestSpecification.withFilters(status, contentType, providerId, startDate, endDate);
        return aiGenerationRequestRepository.findAll(spec, pageable).map(aiMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public AiUsageStatisticsResponse getUsageStatistics() {
        long total = aiGenerationRequestRepository.count();
        long completed = aiGenerationRequestRepository.countByStatus(AiGenerationStatus.COMPLETED);
        long failed = aiGenerationRequestRepository.countByStatus(AiGenerationStatus.FAILED);
        long pending = aiGenerationRequestRepository.countByStatus(AiGenerationStatus.PENDING);
        long processing = aiGenerationRequestRepository.countByStatus(AiGenerationStatus.PROCESSING);
        long totalTokens = aiGenerationRequestRepository.sumTokensUsed();
        double successRate = total == 0 ? 0.0 : (double) completed / total * 100;

        List<AiContentTypeUsage> byContentType = aiGenerationRequestRepository.countGroupedByContentType().stream()
                .map(p -> new AiContentTypeUsage(p.getContentType(), p.getRequestCount()))
                .toList();

        List<AiProviderUsage> byProvider = aiGenerationRequestRepository.countGroupedByProvider().stream()
                .map(p -> new AiProviderUsage(p.getProviderId(), p.getProviderName(), p.getRequestCount(), p.getTotalTokens()))
                .toList();

        return new AiUsageStatisticsResponse(total, completed, failed, pending, processing, totalTokens, successRate,
                byContentType, byProvider);
    }

    @Override
    @Transactional(readOnly = true)
    public TokenUsageReportResponse getTokenUsageReport(TokenUsageReportRequest request) {
        Specification<AiGenerationRequest> spec = AiGenerationRequestSpecification.withFilters(
                null, request.contentType(), request.providerId(), request.startDate(), request.endDate());

        List<AiGenerationRequest> matches = aiGenerationRequestRepository.findAll(spec);

        long totalTokens = matches.stream()
                .map(AiGenerationRequest::getTokensUsed)
                .filter(Objects::nonNull)
                .mapToLong(Integer::longValue)
                .sum();
        double averageTokens = matches.isEmpty() ? 0.0 : (double) totalTokens / matches.size();

        List<AiProviderUsage> byProvider = matches.stream()
                .filter(r -> r.getAiProvider() != null)
                .collect(Collectors.groupingBy(AiGenerationRequest::getAiProvider))
                .entrySet().stream()
                .map(entry -> new AiProviderUsage(
                        entry.getKey().getId(),
                        entry.getKey().getName(),
                        entry.getValue().size(),
                        entry.getValue().stream()
                                .map(AiGenerationRequest::getTokensUsed)
                                .filter(Objects::nonNull)
                                .mapToLong(Integer::longValue)
                                .sum()))
                .toList();

        List<AiContentTypeUsage> byContentType = matches.stream()
                .collect(Collectors.groupingBy(AiGenerationRequest::getContentType))
                .entrySet().stream()
                .map(entry -> new AiContentTypeUsage(entry.getKey(), entry.getValue().size()))
                .toList();

        return new TokenUsageReportResponse(matches.size(), totalTokens, averageTokens, byProvider, byContentType);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AiGenerationRequestResponse> getErrorLogs(Pageable pageable) {
        Specification<AiGenerationRequest> spec =
                AiGenerationRequestSpecification.withFilters(AiGenerationStatus.FAILED, null, null, null, null);
        return aiGenerationRequestRepository.findAll(spec, pageable).map(aiMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AiGenerationRequestResponse> getRetryQueue(Pageable pageable) {
        return aiGenerationRequestRepository
                .findByStatusAndRetryCountLessThanOrderByCreatedAtDesc(AiGenerationStatus.FAILED, MAX_RETRY_ATTEMPTS, pageable)
                .map(aiMapper::toResponse);
    }

    @Override
    public AiGenerationRequestResponse retryGeneration(UUID id) {
        AiGenerationRequest generationRequest = findGenerationRequestOrThrow(id);

        if (generationRequest.getStatus() != AiGenerationStatus.FAILED) {
            throw new InvalidRetryStateException(id, generationRequest.getStatus());
        }
        if (generationRequest.getRetryCount() >= MAX_RETRY_ATTEMPTS) {
            throw new MaxRetryAttemptsExceededException(id, MAX_RETRY_ATTEMPTS);
        }

        AiProvider provider = generationRequest.getAiProvider();
        if (provider == null) {
            throw new AiProviderException("The AI provider originally used for this request no longer exists");
        }

        generationRequest.setRetryCount(generationRequest.getRetryCount() + 1);
        generationRequest.setStatus(AiGenerationStatus.PROCESSING);
        generationRequest.setErrorMessage(null);
        aiGenerationRequestRepository.save(generationRequest);

        attemptGeneration(generationRequest, provider);

        return aiMapper.toResponse(aiGenerationRequestRepository.save(generationRequest));
    }

    @Override
    @Transactional(readOnly = true)
    public AiProviderHealthCheckResponse checkProviderHealth(UUID providerId) {
        return performHealthCheck(findProviderOrThrow(providerId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<AiProviderHealthCheckResponse> checkAllProvidersHealth() {
        return aiProviderRepository.findByActiveTrue().stream()
                .map(this::performHealthCheck)
                .toList();
    }

    // Shared by generateContent() and retryGeneration() - resolves the
    // strategy purely from provider.getProvider() (the vendor enum), so
    // neither caller ever branches on vendor itself.
    private void attemptGeneration(AiGenerationRequest generationRequest, AiProvider provider) {
        try {
            AiCompletionProvider completionProvider = providerFactory.resolve(provider.getProvider());
            AiCompletionResult result = completionProvider.generateCompletion(provider, generationRequest.getPrompt());

            generationRequest.setGeneratedContent(result.content());
            generationRequest.setTokensUsed(result.tokensUsed());
            generationRequest.setStatus(AiGenerationStatus.COMPLETED);
        } catch (RuntimeException ex) {
            // The attempt itself is still a successful API call from the
            // caller's perspective - it's recorded as FAILED, not thrown.
            generationRequest.setStatus(AiGenerationStatus.FAILED);
            generationRequest.setErrorMessage(ex.getMessage());
        }
    }

    // Makes a minimal real call through the same strategy used for actual
    // generation, so a "healthy" result genuinely reflects reachability and
    // valid credentials - not just that the config row exists. This does
    // incur the vendor's normal per-request cost.
    private AiProviderHealthCheckResponse performHealthCheck(AiProvider provider) {
        long startTime = System.currentTimeMillis();
        try {
            AiCompletionProvider completionProvider = providerFactory.resolve(provider.getProvider());
            completionProvider.generateCompletion(provider, HEALTH_CHECK_PROMPT);
            long elapsed = System.currentTimeMillis() - startTime;
            return new AiProviderHealthCheckResponse(provider.getId(), provider.getName(), provider.getProvider(),
                    true, elapsed, null, Instant.now());
        } catch (RuntimeException ex) {
            long elapsed = System.currentTimeMillis() - startTime;
            return new AiProviderHealthCheckResponse(provider.getId(), provider.getName(), provider.getProvider(),
                    false, elapsed, ex.getMessage(), Instant.now());
        }
    }

    private void clearExistingDefault() {
        aiProviderRepository.findByDefaultProviderTrue().ifPresent(existingDefault -> {
            existingDefault.setDefaultProvider(false);
            aiProviderRepository.save(existingDefault);
        });
    }

    private AiProvider resolveProvider(UUID aiProviderId) {
        if (aiProviderId != null) {
            return findProviderOrThrow(aiProviderId);
        }
        return aiProviderRepository.findByDefaultProviderTrue()
                .orElseThrow(NoDefaultAiProviderException::new);
    }

    private AiProvider findProviderOrThrow(UUID id) {
        return aiProviderRepository.findById(id)
                .orElseThrow(() -> new AiProviderNotFoundException(id));
    }

    private AiGenerationRequest findGenerationRequestOrThrow(UUID id) {
        return aiGenerationRequestRepository.findById(id)
                .orElseThrow(() -> new AiGenerationRequestNotFoundException(id));
    }

    private User findUserOrThrow(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));
    }
}

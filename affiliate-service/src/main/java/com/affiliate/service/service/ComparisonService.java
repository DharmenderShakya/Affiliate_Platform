package com.affiliate.service.service;

import com.affiliate.service.dto.request.ComparisonFaqGenerationRequest;
import com.affiliate.service.dto.request.ComparisonFromAiRequest;
import com.affiliate.service.dto.request.ComparisonProductRequest;
import com.affiliate.service.dto.request.ComparisonProsConsGenerationRequest;
import com.affiliate.service.dto.request.ComparisonRequest;
import com.affiliate.service.dto.request.ComparisonSchedulePublicationRequest;
import com.affiliate.service.dto.request.ComparisonSearchRequest;
import com.affiliate.service.dto.response.AiGenerationRequestResponse;
import com.affiliate.service.dto.response.ComparisonResponse;
import com.affiliate.service.dto.response.ComparisonWinnerResponse;
import com.affiliate.service.dto.response.SchemaOrgComparisonResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

public interface ComparisonService {

    ComparisonResponse create(ComparisonRequest request, UUID authorUserId);

    ComparisonResponse update(UUID id, ComparisonRequest request);

    void delete(UUID id);

    ComparisonResponse getById(UUID id);

    ComparisonResponse getBySlug(String slug);

    Page<ComparisonResponse> search(ComparisonSearchRequest criteria, Pageable pageable);

    ComparisonResponse saveDraft(UUID id, ComparisonRequest request);

    ComparisonResponse submitForReview(UUID id);

    ComparisonResponse publish(UUID id);

    ComparisonResponse schedulePublication(UUID id, ComparisonSchedulePublicationRequest request);

    void publishDueScheduledComparisons();

    ComparisonResponse addProduct(UUID comparisonId, ComparisonProductRequest request);

    ComparisonResponse updateProduct(UUID comparisonId, UUID itemId, ComparisonProductRequest request);

    ComparisonResponse removeProduct(UUID comparisonId, UUID itemId);

    ComparisonResponse generateComparisonTable(UUID comparisonId);

    ComparisonResponse createFromAiGeneration(ComparisonFromAiRequest request, UUID authorUserId);

    AiGenerationRequestResponse generateProsAndCons(UUID comparisonId, ComparisonProsConsGenerationRequest request, UUID requestedByUserId);

    AiGenerationRequestResponse generateFaq(UUID comparisonId, ComparisonFaqGenerationRequest request, UUID requestedByUserId);

    ComparisonWinnerResponse getWinnerRecommendation(UUID comparisonId);

    SchemaOrgComparisonResponse generateProductComparisonSchema(UUID comparisonId);

    List<ComparisonResponse> getRelatedComparisons(UUID comparisonId, int limit);

    Page<ComparisonResponse> getPopularComparisons(Pageable pageable);

    Page<ComparisonResponse> getFeaturedComparisons(Pageable pageable);

    void recordView(UUID comparisonId);
}

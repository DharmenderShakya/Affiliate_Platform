package com.affiliate.service.service;

import com.affiliate.service.dto.request.BuyingGuideFaqGenerationRequest;
import com.affiliate.service.dto.request.BuyingGuideFromAiRequest;
import com.affiliate.service.dto.request.BuyingGuideProductRankingRequest;
import com.affiliate.service.dto.request.BuyingGuideProductRequest;
import com.affiliate.service.dto.request.BuyingGuideRequest;
import com.affiliate.service.dto.request.BuyingGuideSchedulePublicationRequest;
import com.affiliate.service.dto.request.BuyingGuideSearchRequest;
import com.affiliate.service.dto.request.BuyingGuideSectionRequest;
import com.affiliate.service.dto.request.BuyingGuideSeoGenerationRequest;
import com.affiliate.service.dto.response.AiGenerationRequestResponse;
import com.affiliate.service.dto.response.BuyingGuideResponse;
import com.affiliate.service.dto.response.SchemaOrgArticleResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

public interface BuyingGuideService {

    BuyingGuideResponse create(BuyingGuideRequest request, UUID authorUserId);

    BuyingGuideResponse update(UUID id, BuyingGuideRequest request);

    void delete(UUID id);

    BuyingGuideResponse getById(UUID id);

    BuyingGuideResponse getBySlug(String slug);

    Page<BuyingGuideResponse> search(BuyingGuideSearchRequest criteria, Pageable pageable);

    BuyingGuideResponse saveDraft(UUID id, BuyingGuideRequest request);

    BuyingGuideResponse submitForReview(UUID id);

    BuyingGuideResponse publish(UUID id);

    BuyingGuideResponse schedulePublication(UUID id, BuyingGuideSchedulePublicationRequest request);

    void publishDueScheduledGuides();

    BuyingGuideResponse addProduct(UUID guideId, BuyingGuideProductRequest request);

    BuyingGuideResponse updateProduct(UUID guideId, UUID itemId, BuyingGuideProductRequest request);

    BuyingGuideResponse removeProduct(UUID guideId, UUID itemId);

    BuyingGuideResponse reorderProducts(UUID guideId, BuyingGuideProductRankingRequest request);

    BuyingGuideResponse addSection(UUID guideId, BuyingGuideSectionRequest request);

    BuyingGuideResponse updateSection(UUID guideId, UUID sectionId, BuyingGuideSectionRequest request);

    BuyingGuideResponse removeSection(UUID guideId, UUID sectionId);

    BuyingGuideResponse createFromAiGeneration(BuyingGuideFromAiRequest request, UUID authorUserId);

    AiGenerationRequestResponse generateSeoMetadata(UUID guideId, BuyingGuideSeoGenerationRequest request, UUID requestedByUserId);

    AiGenerationRequestResponse generateFaq(UUID guideId, BuyingGuideFaqGenerationRequest request, UUID requestedByUserId);

    SchemaOrgArticleResponse generateArticleSchema(UUID guideId);

    List<BuyingGuideResponse> getRelatedGuides(UUID guideId, int limit);

    Page<BuyingGuideResponse> getPopularGuides(Pageable pageable);

    Page<BuyingGuideResponse> getFeaturedGuides(Pageable pageable);

    void recordView(UUID guideId);
}

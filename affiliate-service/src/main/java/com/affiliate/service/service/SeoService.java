package com.affiliate.service.service;

import com.affiliate.service.dto.request.SeoMetadataRequest;
import com.affiliate.service.dto.response.AiGenerationRequestResponse;
import com.affiliate.service.dto.response.BreadcrumbItem;
import com.affiliate.service.dto.response.DuplicateContentGroup;
import com.affiliate.service.dto.response.OpenGraphTagsResponse;
import com.affiliate.service.dto.response.SeoAiOptimizationResponse;
import com.affiliate.service.dto.response.SeoMetadataResponse;
import com.affiliate.service.dto.response.SeoScoreResponse;
import com.affiliate.service.dto.response.SeoValidationResponse;
import com.affiliate.service.dto.response.TwitterCardTagsResponse;
import com.affiliate.service.entity.SeoEntityType;

import java.util.List;
import java.util.UUID;

public interface SeoService {

    SeoMetadataResponse createMetadata(SeoMetadataRequest request);

    SeoMetadataResponse updateMetadata(UUID id, SeoMetadataRequest request);

    SeoMetadataResponse getMetadata(UUID id);

    SeoMetadataResponse getMetadataByEntity(SeoEntityType entityType, UUID entityId);

    AiGenerationRequestResponse generateAiSeo(SeoEntityType entityType, UUID entityId, UUID aiProviderId,
                                               UUID requestedByUserId);

    String generateSitemap();

    String generateRobotsTxt();

    SeoScoreResponse calculateSeoScore(UUID metadataId);

    SeoValidationResponse validateMetadata(SeoMetadataRequest request);

    boolean isDuplicate(SeoEntityType entityType, UUID entityId, String urlPath, UUID excludingId);

    String generateSlug(SeoEntityType entityType, UUID entityId, String titleOverride);

    String generateCanonicalUrl(String urlPath);

    Object generateSchemaOrg(UUID metadataId);

    OpenGraphTagsResponse generateOpenGraphTags(UUID metadataId);

    TwitterCardTagsResponse generateTwitterCardTags(UUID metadataId);

    List<BreadcrumbItem> generateBreadcrumbs(UUID metadataId);

    List<DuplicateContentGroup> detectDuplicateMetaTags();

    List<DuplicateContentGroup> detectDuplicateEntityContent();

    SeoAiOptimizationResponse optimizeWithAi(UUID metadataId, UUID aiProviderId, UUID requestedByUserId);
}

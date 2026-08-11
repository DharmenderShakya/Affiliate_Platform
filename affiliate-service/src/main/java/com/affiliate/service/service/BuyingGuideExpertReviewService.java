package com.affiliate.service.service;

import com.affiliate.service.dto.request.BuyingGuideExpertReviewRequest;
import com.affiliate.service.dto.response.BuyingGuideExpertReviewResponse;

import java.util.Optional;
import java.util.UUID;

public interface BuyingGuideExpertReviewService {

    /** Creates the guide's expert review if none exists yet, otherwise replaces it - one per guide. */
    BuyingGuideExpertReviewResponse upsert(UUID guideId, BuyingGuideExpertReviewRequest request);

    void delete(UUID guideId);

    Optional<BuyingGuideExpertReviewResponse> getByGuide(UUID guideId);
}

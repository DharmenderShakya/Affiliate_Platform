package com.affiliate.service.service;

import com.affiliate.service.dto.request.BrandExpertReviewRequest;
import com.affiliate.service.dto.response.BrandExpertReviewResponse;

import java.util.Optional;
import java.util.UUID;

public interface BrandExpertReviewService {

    /** Creates the brand's expert review if none exists yet, otherwise replaces it - one per brand. */
    BrandExpertReviewResponse upsert(UUID brandId, BrandExpertReviewRequest request);

    void delete(UUID brandId);

    Optional<BrandExpertReviewResponse> getByBrand(UUID brandId);
}

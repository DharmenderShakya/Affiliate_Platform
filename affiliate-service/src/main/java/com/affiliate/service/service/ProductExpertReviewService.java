package com.affiliate.service.service;

import com.affiliate.service.dto.request.ProductExpertReviewRequest;
import com.affiliate.service.dto.response.ProductExpertReviewResponse;

import java.util.Optional;
import java.util.UUID;

public interface ProductExpertReviewService {

    /** Creates the product's expert review if none exists yet, otherwise replaces it - one per product. */
    ProductExpertReviewResponse upsert(UUID productId, ProductExpertReviewRequest request);

    void delete(UUID productId);

    Optional<ProductExpertReviewResponse> getByProduct(UUID productId);
}

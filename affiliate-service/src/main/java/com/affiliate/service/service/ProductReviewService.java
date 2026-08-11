package com.affiliate.service.service;

import com.affiliate.service.dto.request.ProductReviewRequest;
import com.affiliate.service.dto.response.ProductReviewResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

public interface ProductReviewService {

    ProductReviewResponse create(UUID productId, ProductReviewRequest request);

    ProductReviewResponse update(UUID id, ProductReviewRequest request);

    void delete(UUID id);

    /** Admin view - every review (active and hidden), newest first. */
    List<ProductReviewResponse> getAllByProduct(UUID productId);

    /** Storefront view - active reviews only, paginated. */
    Page<ProductReviewResponse> getActiveByProduct(UUID productId, Pageable pageable);
}

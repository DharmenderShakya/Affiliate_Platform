package com.affiliate.service.service;

import com.affiliate.service.dto.request.BrandReviewRequest;
import com.affiliate.service.dto.response.BrandReviewResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

public interface BrandReviewService {

    BrandReviewResponse create(UUID brandId, BrandReviewRequest request);

    BrandReviewResponse update(UUID id, BrandReviewRequest request);

    void delete(UUID id);

    /** Admin view - every review (active and hidden), newest first. */
    List<BrandReviewResponse> getAllByBrand(UUID brandId);

    /** Storefront view - active reviews only, paginated. */
    Page<BrandReviewResponse> getActiveByBrand(UUID brandId, Pageable pageable);
}

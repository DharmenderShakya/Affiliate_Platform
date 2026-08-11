package com.affiliate.service.service;

import com.affiliate.service.dto.response.ProductFaqResponse;
import com.affiliate.service.dto.response.ProductResponse;
import com.affiliate.service.dto.response.ProductReviewResponse;
import com.affiliate.service.dto.response.StoreContentSummary;
import com.affiliate.service.dto.response.StoreProductDetailResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface StoreProductDetailService {

    StoreProductDetailResponse getDetail(String slug);

    Page<ProductReviewResponse> getReviews(String slug, Pageable pageable);

    List<ProductFaqResponse> getFaqs(String slug);

    List<ProductResponse> getRelatedProducts(String slug);

    List<StoreContentSummary> getBuyingGuides(String slug);

    List<StoreContentSummary> getComparisons(String slug);
}

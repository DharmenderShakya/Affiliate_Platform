package com.affiliate.service.service;

import com.affiliate.service.dto.response.BrandFaqResponse;
import com.affiliate.service.dto.response.BrandReviewResponse;
import com.affiliate.service.dto.response.ProductResponse;
import com.affiliate.service.dto.response.StoreBrandDetailResponse;
import com.affiliate.service.dto.response.StoreContentSummary;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface StoreBrandDetailService {

    StoreBrandDetailResponse getDetail(String slug);

    Page<ProductResponse> getProducts(String slug, String keyword, String sort, Integer page, Integer size);

    Page<BrandReviewResponse> getReviews(String slug, Pageable pageable);

    List<BrandFaqResponse> getFaqs(String slug);

    List<StoreContentSummary> getBuyingGuides(String slug);

    List<StoreContentSummary> getComparisons(String slug);

    List<StoreContentSummary> getBlogs(String slug);
}

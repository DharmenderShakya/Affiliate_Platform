package com.affiliate.service.service;

import com.affiliate.service.dto.response.BuyingGuideProductView;
import com.affiliate.service.dto.response.StoreBuyingGuideDetailResponse;
import com.affiliate.service.dto.response.StoreBuyingGuideSummary;
import com.affiliate.service.dto.response.StoreContentSummary;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.UUID;

public interface StoreBuyingGuideService {

    /** Paginated, published-only listing. sort accepts: newest, popularity, rating, az, za. */
    Page<StoreBuyingGuideSummary> search(String keyword, UUID categoryId, String sort, int page, int size);

    StoreBuyingGuideDetailResponse getDetail(String slug);

    List<BuyingGuideProductView> getProducts(String slug);

    List<StoreBuyingGuideSummary> getRelated(String slug, int limit);

    List<StoreContentSummary> getComparisons(String slug, int limit);

    List<StoreContentSummary> getBlogs(String slug, int limit);
}

package com.affiliate.service.service;

import com.affiliate.service.dto.response.ComparisonProductView;
import com.affiliate.service.dto.response.StoreComparisonDetailResponse;
import com.affiliate.service.dto.response.StoreComparisonSummary;
import com.affiliate.service.dto.response.StoreContentSummary;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.UUID;

public interface StoreComparisonService {

    /** Paginated, published-only listing. sort accepts: newest, popularity, rating, az, za. */
    Page<StoreComparisonSummary> search(String keyword, UUID categoryId, UUID brandId, String sort, int page, int size);

    StoreComparisonDetailResponse getDetail(String slug);

    List<ComparisonProductView> getProducts(String slug);

    List<StoreComparisonSummary> getRelated(String slug, int limit);

    List<StoreContentSummary> getBuyingGuides(String slug, int limit);

    List<StoreContentSummary> getBlogs(String slug, int limit);
}

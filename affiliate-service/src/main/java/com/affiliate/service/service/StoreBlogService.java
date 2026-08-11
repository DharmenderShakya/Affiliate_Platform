package com.affiliate.service.service;

import com.affiliate.service.dto.response.BlogCategorySummary;
import com.affiliate.service.dto.response.BlogTagSummary;
import com.affiliate.service.dto.response.ProductResponse;
import com.affiliate.service.dto.response.StoreBlogCategoryResponse;
import com.affiliate.service.dto.response.StoreBlogDetailResponse;
import com.affiliate.service.dto.response.StoreBlogSummary;
import com.affiliate.service.dto.response.StoreBlogTagResponse;
import com.affiliate.service.dto.response.StoreContentSummary;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.UUID;

public interface StoreBlogService {

    /** Categories used by at least one PUBLISHED article, with a count per category - for the listing page's category widget. */
    List<BlogCategorySummary> getBlogCategories();

    /** Tags used by at least one PUBLISHED article, with a count per tag - for the listing page's tag widget. */
    List<BlogTagSummary> getBlogTags();

    /** Paginated, published-only listing. sort accepts: latest, oldest, popular, mostViewed, az, za. */
    Page<StoreBlogSummary> search(String keyword, UUID categoryId, UUID tagId, String sort, int page, int size);

    StoreBlogDetailResponse getDetail(String slug);

    StoreBlogCategoryResponse getByCategory(String categorySlug, int page, int size);

    StoreBlogTagResponse getByTag(String tagSlug, int page, int size);

    List<StoreBlogSummary> getRelated(String slug, int limit);

    /** Derived from the article's own category (blogs have no direct product relation). */
    List<ProductResponse> getProducts(String slug, int limit);

    List<StoreContentSummary> getBuyingGuides(String slug, int limit);

    List<StoreContentSummary> getComparisons(String slug, int limit);
}

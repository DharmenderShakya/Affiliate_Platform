package com.affiliate.service.dto.response;

import java.util.List;

/** Aggregate payload for GET /store/home - everything affiliate-store's home page needs in one call. */
public record StoreHomeResponse(
        List<BannerResponse> banners,
        List<StoreCategorySummary> featuredCategories,
        List<ProductResponse> featuredProducts,
        List<ProductResponse> trendingProducts,
        List<StoreCategorySummary> topCategories,
        List<StoreBrandSummary> popularBrands,
        List<StoreContentSummary> latestBlogs,
        List<StoreContentSummary> buyingGuides,
        List<StoreContentSummary> comparisons
) {
}

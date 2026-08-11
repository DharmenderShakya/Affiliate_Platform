package com.affiliate.service.dto.response;

import java.util.List;

/**
 * Everything the brand page needs for its "above the fold" sections
 * (brand info/stats, curated product rails, pros/cons, expert review,
 * related brands) in one call. The full searchable/sortable product grid,
 * reviews, buying guides, comparisons and blogs are separate, dedicated
 * endpoints - see StoreBrandController.
 */
public record StoreBrandDetailResponse(
        BrandResponse brand,
        long productCount,
        List<StoreCategorySummary> categories,
        List<ProductResponse> featuredProducts,
        List<ProductResponse> latestProducts,
        List<ProductResponse> bestSellingProducts,
        List<ProductResponse> topRatedProducts,
        List<BrandProsConsResponse> prosAndCons,
        BrandExpertReviewResponse expertReview,
        List<StoreBrandSummary> relatedBrands
) {
}

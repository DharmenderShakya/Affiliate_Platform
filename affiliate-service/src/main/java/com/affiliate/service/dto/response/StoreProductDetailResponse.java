package com.affiliate.service.dto.response;

import java.util.List;

/**
 * Everything the product details page needs for its "above the fold"
 * sections (summary, gallery, purchase box, features, specs, pros/cons,
 * rating breakdown, expert review) in one call. Reviews/FAQs/related
 * products/buying guides/comparisons are separate, dedicated endpoints -
 * see StoreProductController - since they're independently paginated or
 * cross-entity lookups.
 */
public record StoreProductDetailResponse(
        ProductResponse product,
        List<ProductImageResponse> gallery,
        List<ProductAttributeResponse> features,
        List<ProductSpecificationResponse> specifications,
        List<ProductProsConsResponse> prosAndCons,
        List<ProductRatingBreakdownResponse> ratingBreakdown,
        ProductExpertReviewResponse expertReview
) {
}

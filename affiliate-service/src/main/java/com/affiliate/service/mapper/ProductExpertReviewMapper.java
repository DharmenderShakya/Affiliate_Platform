package com.affiliate.service.mapper;

import com.affiliate.service.dto.response.ProductExpertReviewResponse;
import com.affiliate.service.entity.ProductExpertReview;
import org.springframework.stereotype.Component;

@Component
public class ProductExpertReviewMapper {

    public ProductExpertReviewResponse toResponse(ProductExpertReview entity) {
        return new ProductExpertReviewResponse(
                entity.getId(),
                entity.getOverview(),
                entity.getPerformance(),
                entity.getComfort(),
                entity.getDesign(),
                entity.getBuildQuality(),
                entity.getWhoShouldBuy(),
                entity.getWhoShouldAvoid(),
                entity.getFinalVerdict()
        );
    }
}

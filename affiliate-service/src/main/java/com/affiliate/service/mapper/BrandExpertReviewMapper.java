package com.affiliate.service.mapper;

import com.affiliate.service.dto.response.BrandExpertReviewResponse;
import com.affiliate.service.entity.BrandExpertReview;
import org.springframework.stereotype.Component;

@Component
public class BrandExpertReviewMapper {

    public BrandExpertReviewResponse toResponse(BrandExpertReview entity) {
        return new BrandExpertReviewResponse(
                entity.getId(),
                entity.getOverview(),
                entity.getProductQuality(),
                entity.getCustomerService(),
                entity.getReputation(),
                entity.getValueForMoney(),
                entity.getWhoShouldBuy(),
                entity.getWhoShouldAvoid(),
                entity.getFinalVerdict()
        );
    }
}

package com.affiliate.service.mapper;

import com.affiliate.service.dto.response.BuyingGuideExpertReviewResponse;
import com.affiliate.service.entity.BuyingGuideExpertReview;
import org.springframework.stereotype.Component;

@Component
public class BuyingGuideExpertReviewMapper {

    public BuyingGuideExpertReviewResponse toResponse(BuyingGuideExpertReview entity) {
        return new BuyingGuideExpertReviewResponse(
                entity.getId(),
                entity.getOverview(),
                entity.getPerformance(),
                entity.getComfort(),
                entity.getDurability(),
                entity.getValue(),
                entity.getWhoShouldBuy(),
                entity.getWhoShouldAvoid(),
                entity.getFinalVerdict()
        );
    }
}

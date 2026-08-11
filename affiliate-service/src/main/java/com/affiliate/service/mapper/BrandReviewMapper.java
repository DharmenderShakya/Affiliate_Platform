package com.affiliate.service.mapper;

import com.affiliate.service.dto.response.BrandReviewResponse;
import com.affiliate.service.entity.BrandReview;
import org.springframework.stereotype.Component;

@Component
public class BrandReviewMapper {

    public BrandReviewResponse toResponse(BrandReview entity) {
        return new BrandReviewResponse(
                entity.getId(),
                entity.getReviewerName(),
                entity.getRating(),
                entity.getTitle(),
                entity.getBody(),
                entity.isActive(),
                entity.getCreatedAt()
        );
    }
}

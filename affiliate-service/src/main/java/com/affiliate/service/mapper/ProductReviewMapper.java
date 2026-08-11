package com.affiliate.service.mapper;

import com.affiliate.service.dto.response.ProductReviewResponse;
import com.affiliate.service.entity.ProductReview;
import org.springframework.stereotype.Component;

@Component
public class ProductReviewMapper {

    public ProductReviewResponse toResponse(ProductReview entity) {
        return new ProductReviewResponse(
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

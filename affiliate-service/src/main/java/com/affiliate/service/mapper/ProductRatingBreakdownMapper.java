package com.affiliate.service.mapper;

import com.affiliate.service.dto.response.ProductRatingBreakdownResponse;
import com.affiliate.service.entity.ProductRatingBreakdown;
import org.springframework.stereotype.Component;

@Component
public class ProductRatingBreakdownMapper {

    public ProductRatingBreakdownResponse toResponse(ProductRatingBreakdown entity) {
        return new ProductRatingBreakdownResponse(entity.getId(), entity.getCategory(), entity.getScore(), entity.getDisplayOrder());
    }
}

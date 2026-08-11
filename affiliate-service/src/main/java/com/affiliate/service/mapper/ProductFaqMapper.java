package com.affiliate.service.mapper;

import com.affiliate.service.dto.response.ProductFaqResponse;
import com.affiliate.service.entity.ProductFaq;
import org.springframework.stereotype.Component;

@Component
public class ProductFaqMapper {

    public ProductFaqResponse toResponse(ProductFaq entity) {
        return new ProductFaqResponse(entity.getId(), entity.getQuestion(), entity.getAnswer(), entity.getDisplayOrder());
    }
}

package com.affiliate.service.mapper;

import com.affiliate.service.dto.response.ProductProsConsResponse;
import com.affiliate.service.entity.ProductProsCons;
import org.springframework.stereotype.Component;

@Component
public class ProductProsConsMapper {

    public ProductProsConsResponse toResponse(ProductProsCons entity) {
        return new ProductProsConsResponse(entity.getId(), entity.getType(), entity.getText(), entity.getDisplayOrder());
    }
}

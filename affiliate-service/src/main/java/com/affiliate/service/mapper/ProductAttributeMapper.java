package com.affiliate.service.mapper;

import com.affiliate.service.dto.response.ProductAttributeResponse;
import com.affiliate.service.entity.ProductAttribute;
import org.springframework.stereotype.Component;

@Component
public class ProductAttributeMapper {

    public ProductAttributeResponse toResponse(ProductAttribute attribute) {
        return new ProductAttributeResponse(
                attribute.getId(),
                attribute.getProduct().getId(),
                attribute.getName(),
                attribute.getValue(),
                attribute.getDisplayOrder()
        );
    }
}

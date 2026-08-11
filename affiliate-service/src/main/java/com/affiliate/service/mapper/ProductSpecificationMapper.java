package com.affiliate.service.mapper;

import com.affiliate.service.dto.response.ProductSpecificationResponse;
import com.affiliate.service.entity.ProductSpecification;
import org.springframework.stereotype.Component;

@Component
public class ProductSpecificationMapper {

    public ProductSpecificationResponse toResponse(ProductSpecification specification) {
        return new ProductSpecificationResponse(
                specification.getId(),
                specification.getProduct().getId(),
                specification.getName(),
                specification.getValue(),
                specification.getDisplayOrder()
        );
    }
}

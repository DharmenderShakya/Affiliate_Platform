package com.affiliate.service.mapper;

import com.affiliate.service.dto.response.ProductImageResponse;
import com.affiliate.service.entity.ProductImage;
import org.springframework.stereotype.Component;

@Component
public class ProductImageMapper {

    public ProductImageResponse toResponse(ProductImage image) {
        return new ProductImageResponse(
                image.getId(),
                image.getProduct().getId(),
                image.getImageUrl(),
                image.getAltText(),
                image.getDisplayOrder(),
                image.isPrimary()
        );
    }
}

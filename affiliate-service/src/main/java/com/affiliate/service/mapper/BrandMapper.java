package com.affiliate.service.mapper;

import com.affiliate.service.dto.response.BrandResponse;
import com.affiliate.service.entity.Brand;
import org.springframework.stereotype.Component;

@Component
public class BrandMapper {

    public BrandResponse toResponse(Brand brand) {
        return new BrandResponse(
                brand.getId(),
                brand.getName(),
                brand.getSlug(),
                brand.getDescription(),
                brand.getLogoUrl(),
                brand.getBannerUrl(),
                brand.getWebsiteUrl(),
                brand.getCountry(),
                brand.getFoundedYear(),
                brand.getHeadquarters(),
                brand.getRating(),
                brand.getReviewCount(),
                brand.getDisplayOrder(),
                brand.isActive(),
                brand.getCreatedAt(),
                brand.getUpdatedAt()
        );
    }
}

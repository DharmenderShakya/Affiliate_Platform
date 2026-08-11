package com.affiliate.service.mapper;

import com.affiliate.service.dto.response.BannerResponse;
import com.affiliate.service.entity.Banner;
import org.springframework.stereotype.Component;

@Component
public class BannerMapper {

    public BannerResponse toResponse(Banner banner) {
        return new BannerResponse(
                banner.getId(),
                banner.getTitle(),
                banner.getSubtitle(),
                banner.getImageUrl(),
                banner.getCtaText(),
                banner.getCtaLink(),
                banner.getDisplayOrder(),
                banner.isActive(),
                banner.getCreatedAt(),
                banner.getUpdatedAt()
        );
    }
}

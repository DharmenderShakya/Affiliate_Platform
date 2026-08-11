package com.affiliate.service.mapper;

import com.affiliate.service.dto.response.CategoryPageSectionResponse;
import com.affiliate.service.entity.CategoryPageSection;
import org.springframework.stereotype.Component;

@Component
public class CategoryPageSectionMapper {

    public CategoryPageSectionResponse toResponse(CategoryPageSection entity) {
        return new CategoryPageSectionResponse(
                entity.getId(),
                entity.getCategory().getId(),
                entity.getSectionType(),
                entity.getDisplayOrder(),
                entity.getTitle(),
                entity.getSubtitle(),
                entity.getImageUrl(),
                entity.getCtaText(),
                entity.getCtaLink(),
                entity.getContent(),
                entity.getItemLimit(),
                entity.isActive()
        );
    }
}

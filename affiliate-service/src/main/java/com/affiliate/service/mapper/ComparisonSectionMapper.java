package com.affiliate.service.mapper;

import com.affiliate.service.dto.response.ComparisonSectionResponse;
import com.affiliate.service.entity.ComparisonSection;
import org.springframework.stereotype.Component;

@Component
public class ComparisonSectionMapper {

    public ComparisonSectionResponse toResponse(ComparisonSection entity) {
        return new ComparisonSectionResponse(
                entity.getId(),
                entity.getComparison().getId(),
                entity.getTitle(),
                entity.getContent(),
                entity.getDisplayOrder()
        );
    }
}

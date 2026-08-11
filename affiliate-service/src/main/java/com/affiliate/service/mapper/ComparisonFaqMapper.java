package com.affiliate.service.mapper;

import com.affiliate.service.dto.response.ComparisonFaqResponse;
import com.affiliate.service.entity.ComparisonFaq;
import org.springframework.stereotype.Component;

@Component
public class ComparisonFaqMapper {

    public ComparisonFaqResponse toResponse(ComparisonFaq entity) {
        return new ComparisonFaqResponse(
                entity.getId(),
                entity.getQuestion(),
                entity.getAnswer(),
                entity.getDisplayOrder()
        );
    }
}

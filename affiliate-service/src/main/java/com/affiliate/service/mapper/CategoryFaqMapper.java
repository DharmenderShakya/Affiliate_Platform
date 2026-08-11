package com.affiliate.service.mapper;

import com.affiliate.service.dto.response.CategoryFaqResponse;
import com.affiliate.service.entity.CategoryFaq;
import org.springframework.stereotype.Component;

@Component
public class CategoryFaqMapper {

    public CategoryFaqResponse toResponse(CategoryFaq entity) {
        return new CategoryFaqResponse(entity.getId(), entity.getQuestion(), entity.getAnswer(), entity.getDisplayOrder());
    }
}

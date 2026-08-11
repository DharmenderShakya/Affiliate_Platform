package com.affiliate.service.mapper;

import com.affiliate.service.dto.response.BrandFaqResponse;
import com.affiliate.service.entity.BrandFaq;
import org.springframework.stereotype.Component;

@Component
public class BrandFaqMapper {

    public BrandFaqResponse toResponse(BrandFaq entity) {
        return new BrandFaqResponse(entity.getId(), entity.getQuestion(), entity.getAnswer(), entity.getDisplayOrder());
    }
}

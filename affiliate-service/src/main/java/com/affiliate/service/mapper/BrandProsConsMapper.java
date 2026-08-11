package com.affiliate.service.mapper;

import com.affiliate.service.dto.response.BrandProsConsResponse;
import com.affiliate.service.entity.BrandProsCons;
import org.springframework.stereotype.Component;

@Component
public class BrandProsConsMapper {

    public BrandProsConsResponse toResponse(BrandProsCons entity) {
        return new BrandProsConsResponse(entity.getId(), entity.getType(), entity.getText(), entity.getDisplayOrder());
    }
}

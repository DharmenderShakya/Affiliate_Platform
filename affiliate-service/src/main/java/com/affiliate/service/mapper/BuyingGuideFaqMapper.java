package com.affiliate.service.mapper;

import com.affiliate.service.dto.response.BuyingGuideFaqResponse;
import com.affiliate.service.entity.BuyingGuideFaq;
import org.springframework.stereotype.Component;

@Component
public class BuyingGuideFaqMapper {

    public BuyingGuideFaqResponse toResponse(BuyingGuideFaq entity) {
        return new BuyingGuideFaqResponse(
                entity.getId(),
                entity.getQuestion(),
                entity.getAnswer(),
                entity.getDisplayOrder()
        );
    }
}

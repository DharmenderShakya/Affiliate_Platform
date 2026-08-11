package com.affiliate.service.mapper;

import com.affiliate.service.dto.response.BlogFaqResponse;
import com.affiliate.service.entity.BlogFaq;
import org.springframework.stereotype.Component;

@Component
public class BlogFaqMapper {

    public BlogFaqResponse toResponse(BlogFaq entity) {
        return new BlogFaqResponse(
                entity.getId(),
                entity.getQuestion(),
                entity.getAnswer(),
                entity.getDisplayOrder()
        );
    }
}

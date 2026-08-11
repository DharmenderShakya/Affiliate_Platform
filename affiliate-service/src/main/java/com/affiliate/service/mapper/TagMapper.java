package com.affiliate.service.mapper;

import com.affiliate.service.dto.response.TagResponse;
import com.affiliate.service.entity.Tag;
import org.springframework.stereotype.Component;

@Component
public class TagMapper {

    public TagResponse toResponse(Tag tag) {
        return new TagResponse(tag.getId(), tag.getName(), tag.getSlug(), tag.getDescription());
    }
}

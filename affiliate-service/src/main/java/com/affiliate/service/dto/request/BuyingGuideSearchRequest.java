package com.affiliate.service.dto.request;

import com.affiliate.service.entity.BuyingGuideStatus;

import java.util.UUID;

public record BuyingGuideSearchRequest(
        String keyword,
        UUID categoryId,
        UUID tagId,
        UUID authorId,
        BuyingGuideStatus status,
        Boolean featured,
        Boolean aiGenerated
) {
}

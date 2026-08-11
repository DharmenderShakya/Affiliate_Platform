package com.affiliate.service.dto.response;

import java.util.UUID;

public record BuyingGuideSectionResponse(
        UUID id,
        UUID buyingGuideId,
        String title,
        String content,
        int displayOrder
) {
}

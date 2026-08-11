package com.affiliate.service.dto.response;

import java.util.UUID;

public record ProductImageResponse(
        UUID id,
        UUID productId,
        String imageUrl,
        String altText,
        int displayOrder,
        boolean primary
) {
}

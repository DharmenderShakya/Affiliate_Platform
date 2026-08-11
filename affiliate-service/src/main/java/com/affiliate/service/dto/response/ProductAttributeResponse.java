package com.affiliate.service.dto.response;

import java.util.UUID;

public record ProductAttributeResponse(
        UUID id,
        UUID productId,
        String name,
        String value,
        int displayOrder
) {
}

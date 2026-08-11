package com.affiliate.service.dto.response;

import com.affiliate.service.entity.ProsConsType;

import java.util.UUID;

public record ProductProsConsResponse(
        UUID id,
        ProsConsType type,
        String text,
        int displayOrder
) {
}

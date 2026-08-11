package com.affiliate.service.dto.response;

import com.affiliate.service.entity.RobotsDirectiveType;

import java.time.Instant;
import java.util.UUID;

public record RobotsRuleResponse(
        UUID id,
        String userAgent,
        RobotsDirectiveType directiveType,
        String path,
        int displayOrder,
        Instant createdAt,
        Instant updatedAt
) {
}

package com.affiliate.service.dto.response;

import java.time.Instant;
import java.util.UUID;

public record SettingGroupResponse(
        UUID id,
        String groupName,
        String description,
        int displayOrder,
        boolean active,
        Instant createdAt,
        Instant updatedAt
) {
}

package com.affiliate.service.dto.response;

import java.util.List;
import java.util.UUID;

// The shape a settings-management screen actually renders against: one
// section/tab per group, with its settings nested inside.
public record SettingGroupWithSettingsResponse(
        UUID id,
        String groupName,
        String description,
        int displayOrder,
        boolean active,
        List<SettingResponse> settings
) {
}

package com.affiliate.service.dto.response;

import com.affiliate.service.entity.SettingType;

import java.time.Instant;
import java.util.UUID;

// settingValue is expected to be masked by the service layer when encrypted
// is true (e.g. "********") rather than the real decrypted value - this DTO
// just carries whatever string the service puts in it.
public record SettingResponse(
        UUID id,
        UUID settingGroupId,
        String settingGroupName,
        String settingKey,
        String settingLabel,
        String settingValue,
        String defaultValue,
        SettingType settingType,
        boolean required,
        boolean editable,
        boolean encrypted,
        String placeholder,
        String helpText,
        int displayOrder,
        boolean active,
        UUID createdById,
        String createdByName,
        UUID updatedById,
        String updatedByName,
        Instant createdAt,
        Instant updatedAt
) {
}

package com.affiliate.service.dto.response;

import com.affiliate.service.entity.SettingAuditAction;

import java.time.Instant;
import java.util.UUID;

// oldValue/newValue are pre-masked by the writer (SettingServiceImpl) when
// the setting is encrypted - this DTO just carries whatever string was
// actually persisted to the log.
public record SettingAuditLogResponse(
        UUID id,
        String settingKey,
        SettingAuditAction action,
        String oldValue,
        String newValue,
        UUID changedById,
        String changedByName,
        Instant changedAt
) {
}

package com.affiliate.service.dto.response;

import com.affiliate.service.entity.SettingType;

// Unlike SettingExportItem, settingValue/defaultValue are the raw stored
// values (ciphertext, if encrypted) - never masked or nulled. A backup is
// meant to restore this exact system to this exact state using the same
// settings.encryption.secret, so it must preserve ciphertext byte-for-byte;
// it is not meant to be shared, unlike an export.
public record SettingBackupItem(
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
        int displayOrder
) {
}

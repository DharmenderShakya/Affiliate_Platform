package com.affiliate.service.dto.response;

import com.affiliate.service.entity.SettingType;

// Portable setting representation for GET /settings/export - references its
// group by name (not internal id), since ids are instance-specific and this
// is meant to be re-importable into a different database. The service layer
// is responsible for never putting a real decrypted value here when
// encrypted is true.
public record SettingExportItem(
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

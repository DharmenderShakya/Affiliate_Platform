package com.affiliate.service.dto.request;

import com.affiliate.service.entity.SettingType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// Defines/updates a setting's full definition (label, type, defaults, ...).
// For the common case of just changing a value, see SettingValueUpdate /
// BulkSettingUpdateRequest instead.
public record SettingRequest(
        @NotNull Long settingGroupId,
        @NotBlank @Size(max = 150) String settingKey,
        @NotBlank @Size(max = 200) String settingLabel,
        String settingValue,
        String defaultValue,
        @NotNull SettingType settingType,
        Boolean required,
        Boolean editable,
        Boolean encrypted,
        @Size(max = 255) String placeholder,
        @Size(max = 500) String helpText,
        Integer displayOrder,
        Boolean active
) {
}

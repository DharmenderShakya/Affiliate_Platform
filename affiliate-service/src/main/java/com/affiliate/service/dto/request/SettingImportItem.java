package com.affiliate.service.dto.request;

import com.affiliate.service.entity.SettingType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

// Mirrors SettingExportItem's shape (round-trippable with GET /settings/export)
// but is a distinct type to keep dto.request from depending on dto.response.
public record SettingImportItem(
        @NotBlank String settingGroupName,
        @NotBlank String settingKey,
        @NotBlank String settingLabel,
        String settingValue,
        String defaultValue,
        @NotNull SettingType settingType,
        Boolean required,
        Boolean editable,
        Boolean encrypted,
        String placeholder,
        String helpText,
        Integer displayOrder
) {
}

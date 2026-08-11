package com.affiliate.service.dto.request;

import jakarta.validation.constraints.NotBlank;

public record SettingValueUpdate(
        @NotBlank String settingKey,
        String settingValue
) {
}

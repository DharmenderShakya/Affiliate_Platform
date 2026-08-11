package com.affiliate.service.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record BulkSettingUpdateRequest(
        @NotEmpty List<@Valid SettingValueUpdate> settings
) {
}

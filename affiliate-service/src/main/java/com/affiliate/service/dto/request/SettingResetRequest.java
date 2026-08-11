package com.affiliate.service.dto.request;

import java.util.List;

// settingKeys null/empty means "reset every setting to its default"; a
// populated list resets only those keys.
public record SettingResetRequest(
        List<String> settingKeys
) {
}

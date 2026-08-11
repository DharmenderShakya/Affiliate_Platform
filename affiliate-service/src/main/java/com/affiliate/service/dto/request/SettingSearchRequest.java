package com.affiliate.service.dto.request;

import com.affiliate.service.entity.SettingType;

public record SettingSearchRequest(
        String keyword,
        Long settingGroupId,
        SettingType settingType,
        Boolean active,
        Boolean required,
        Boolean encrypted
) {
}

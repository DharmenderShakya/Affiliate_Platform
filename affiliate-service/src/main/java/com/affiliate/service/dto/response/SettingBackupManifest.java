package com.affiliate.service.dto.response;

import java.time.Instant;
import java.util.List;

public record SettingBackupManifest(
        Instant createdAt,
        int settingCount,
        List<SettingBackupItem> settings
) {
}

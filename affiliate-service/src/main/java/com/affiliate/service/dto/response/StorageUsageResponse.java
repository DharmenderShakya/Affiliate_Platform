package com.affiliate.service.dto.response;

import java.time.Instant;
import java.util.List;

public record StorageUsageResponse(
        long activeFiles,
        long activeBytes,
        long deletedFiles,
        long deletedBytes,
        List<ModuleUsageBreakdown> byModuleType,
        List<ProviderUsageBreakdown> byStorageProvider,
        Instant generatedAt
) {
}

package com.affiliate.service.dto.response;

import com.affiliate.service.entity.StorageProvider;

public record ProviderUsageBreakdown(StorageProvider storageProvider, long count, long totalBytes) {
}

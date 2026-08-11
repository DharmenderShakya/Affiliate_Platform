package com.affiliate.service.dto.response;

import com.affiliate.service.entity.MediaModuleType;

public record ModuleUsageBreakdown(MediaModuleType moduleType, long count, long totalBytes) {
}

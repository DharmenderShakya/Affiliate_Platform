package com.affiliate.service.dto.request;

import com.affiliate.service.entity.AiContentType;

import java.time.Instant;
import java.util.UUID;

public record TokenUsageReportRequest(
        Instant startDate,
        Instant endDate,
        UUID providerId,
        AiContentType contentType
) {
}

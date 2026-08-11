package com.affiliate.service.dto.response;

import com.affiliate.service.entity.AiContentType;

public record AiContentTypeUsage(AiContentType contentType, long requestCount) {
}

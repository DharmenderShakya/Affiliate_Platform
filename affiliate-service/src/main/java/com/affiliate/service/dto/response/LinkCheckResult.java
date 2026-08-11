package com.affiliate.service.dto.response;

public record LinkCheckResult(
        String url,
        boolean reachable,
        Integer statusCode,
        String errorMessage
) {
}

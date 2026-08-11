package com.affiliate.service.dto.response;

public record OpenGraphTagsResponse(
        String ogTitle,
        String ogDescription,
        String ogImage,
        String ogUrl,
        String ogType
) {
}

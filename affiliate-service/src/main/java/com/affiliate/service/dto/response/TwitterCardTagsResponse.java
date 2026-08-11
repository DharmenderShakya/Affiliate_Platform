package com.affiliate.service.dto.response;

public record TwitterCardTagsResponse(
        String twitterCard,
        String twitterTitle,
        String twitterDescription,
        String twitterImage
) {
}

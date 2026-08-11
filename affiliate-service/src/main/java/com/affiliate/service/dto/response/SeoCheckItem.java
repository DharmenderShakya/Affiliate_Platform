package com.affiliate.service.dto.response;

public record SeoCheckItem(
        String rule,
        boolean passed,
        int weight,
        String message
) {
}

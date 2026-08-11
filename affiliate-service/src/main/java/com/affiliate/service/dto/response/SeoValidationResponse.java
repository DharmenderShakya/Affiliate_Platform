package com.affiliate.service.dto.response;

import java.util.List;

public record SeoValidationResponse(
        boolean valid,
        List<String> errors,
        List<String> warnings
) {
}

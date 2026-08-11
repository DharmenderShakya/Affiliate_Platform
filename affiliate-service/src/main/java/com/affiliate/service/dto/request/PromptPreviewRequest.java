package com.affiliate.service.dto.request;

import java.util.Map;

public record PromptPreviewRequest(
        Map<String, String> variables
) {
}

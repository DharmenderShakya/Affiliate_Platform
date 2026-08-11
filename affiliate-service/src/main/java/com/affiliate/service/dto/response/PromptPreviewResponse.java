package com.affiliate.service.dto.response;

public record PromptPreviewResponse(
        String renderedPrompt,
        int versionNumber
) {
}

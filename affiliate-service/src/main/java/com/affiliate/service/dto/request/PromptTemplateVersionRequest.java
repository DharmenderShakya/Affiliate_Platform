package com.affiliate.service.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PromptTemplateVersionRequest(
        @NotBlank @Size(max = 8000) String promptText,
        @Size(max = 500) String changeNotes
) {
}

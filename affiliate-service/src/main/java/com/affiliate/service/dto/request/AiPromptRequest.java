package com.affiliate.service.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record AiPromptRequest(
        UUID referenceId,
        @NotBlank @Size(max = 4000) String prompt,
        UUID aiProviderId
) {
}

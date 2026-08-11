package com.affiliate.service.dto.response;

import java.time.Instant;
import java.util.UUID;

public record PromptTemplateVersionResponse(
        UUID id,
        UUID promptTemplateId,
        int versionNumber,
        String promptText,
        String changeNotes,
        UUID createdById,
        String createdByName,
        Instant createdAt
) {
}

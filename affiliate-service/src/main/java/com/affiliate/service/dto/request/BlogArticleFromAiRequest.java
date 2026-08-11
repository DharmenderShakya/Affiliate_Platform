package com.affiliate.service.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.UUID;

public record BlogArticleFromAiRequest(
        @NotNull UUID generationRequestId,
        @NotBlank @Size(max = 250) String title,
        @Size(max = 280) String slug,
        @Size(max = 500) String excerpt,
        UUID categoryId,
        List<UUID> tagIds,
        Boolean featured
) {
}

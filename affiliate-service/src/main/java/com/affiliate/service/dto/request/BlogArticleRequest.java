package com.affiliate.service.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

import java.util.List;
import java.util.UUID;

public record BlogArticleRequest(
        @NotBlank @Size(max = 250) String title,
        @Size(max = 280) String slug,
        @Size(max = 500) String excerpt,
        @NotBlank String content,
        @URL @Size(max = 500) String featuredImageUrl,
        UUID categoryId,
        List<UUID> tagIds,
        Boolean featured
) {
}

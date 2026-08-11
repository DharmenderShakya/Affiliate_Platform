package com.affiliate.service.dto.request;

import com.affiliate.service.entity.SeoEntityType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

import java.util.UUID;

public record SeoMetadataRequest(
        @NotNull SeoEntityType entityType,
        UUID entityId,
        @Size(max = 500) String urlPath,
        @Size(max = 70) String metaTitle,
        @Size(max = 160) String metaDescription,
        @Size(max = 500) String metaKeywords,
        @URL @Size(max = 500) String canonicalUrl,
        Boolean robotsIndex,
        Boolean robotsFollow,
        @Size(max = 70) String ogTitle,
        @Size(max = 160) String ogDescription,
        @URL @Size(max = 500) String ogImageUrl,
        @Size(max = 70) String twitterTitle,
        @Size(max = 160) String twitterDescription,
        @URL @Size(max = 500) String twitterImageUrl
) {
}

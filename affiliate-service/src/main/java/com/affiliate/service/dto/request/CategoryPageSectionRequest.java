package com.affiliate.service.dto.request;

import com.affiliate.service.entity.CategoryPageSectionType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

public record CategoryPageSectionRequest(
        @NotNull CategoryPageSectionType sectionType,
        Integer displayOrder,
        @Size(max = 200) String title,
        @Size(max = 500) String subtitle,
        @URL @Size(max = 500) String imageUrl,
        @Size(max = 60) String ctaText,
        @Size(max = 500) String ctaLink,
        String content,
        @Min(1) Integer itemLimit,
        Boolean active
) {
}

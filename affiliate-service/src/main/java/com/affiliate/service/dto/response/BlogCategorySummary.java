package com.affiliate.service.dto.response;

import java.util.UUID;

public record BlogCategorySummary(UUID categoryId, String categoryName, String categorySlug, long articleCount) {
}

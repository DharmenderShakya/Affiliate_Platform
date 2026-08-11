package com.affiliate.service.dto.response;

import java.util.UUID;

public record BlogTagSummary(UUID tagId, String tagName, String tagSlug, long articleCount) {
}

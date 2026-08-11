package com.affiliate.service.dto.response;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record SeoAuditResponse(
        int totalPages,
        int averageScore,
        int pagesMissingTitle,
        int pagesMissingDescription,
        int pagesMissingCanonical,
        int noIndexPages,
        List<UUID> lowScoringPageIds,
        List<DuplicateContentGroup> duplicateTitleGroups,
        List<DuplicateContentGroup> duplicateDescriptionGroups,
        Instant generatedAt
) {
}

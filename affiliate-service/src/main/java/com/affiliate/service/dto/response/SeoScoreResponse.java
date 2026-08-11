package com.affiliate.service.dto.response;

import java.util.List;
import java.util.UUID;

public record SeoScoreResponse(
        UUID metadataId,
        int score,
        String grade,
        List<SeoCheckItem> checks
) {
}

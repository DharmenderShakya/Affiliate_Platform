package com.affiliate.service.dto.request;

import jakarta.validation.constraints.NotEmpty;

import java.util.List;
import java.util.UUID;

public record BuyingGuideProductRankingRequest(
        @NotEmpty List<UUID> orderedItemIds
) {
}

package com.affiliate.service.dto.response;

import java.util.UUID;

/** Lightweight compared-product preview for the comparison listing card ("Products Being Compared"). */
public record StoreComparisonProductBrief(
        UUID productId,
        String name,
        String slug,
        String imageUrl
) {
}

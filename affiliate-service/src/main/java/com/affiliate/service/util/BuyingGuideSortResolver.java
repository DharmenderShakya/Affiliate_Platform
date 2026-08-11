package com.affiliate.service.util;

import org.springframework.data.domain.Sort;

/**
 * Translates the storefront's named sort options into a Spring Data Sort
 * for the DB-sortable cases. "rating" is NOT handled here - a guide's
 * rating is computed at read time from its recommended products' ratings,
 * not a DB column, so StoreBuyingGuideServiceImpl sorts that case in memory.
 */
public final class BuyingGuideSortResolver {

    private BuyingGuideSortResolver() {
    }

    public static boolean isComputedRatingSort(String sortKey) {
        return sortKey != null && sortKey.trim().equalsIgnoreCase("rating");
    }

    public static Sort resolve(String sortKey) {
        if (sortKey == null) {
            return defaultSort();
        }

        return switch (sortKey.trim().toLowerCase()) {
            case "newest" -> Sort.by(Sort.Direction.DESC, "publishedAt");
            case "popularity" -> Sort.by(Sort.Direction.DESC, "viewCount");
            case "az" -> Sort.by(Sort.Direction.ASC, "title");
            case "za" -> Sort.by(Sort.Direction.DESC, "title");
            default -> defaultSort();
        };
    }

    private static Sort defaultSort() {
        return Sort.by(Sort.Direction.DESC, "publishedAt");
    }
}

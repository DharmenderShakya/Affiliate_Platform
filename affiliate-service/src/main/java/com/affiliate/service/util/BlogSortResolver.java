package com.affiliate.service.util;

import org.springframework.data.domain.Sort;

/**
 * Translates the storefront's named sort options into a Spring Data Sort.
 * Unlike buying guides/comparisons, every blog sort option is a real DB
 * column (publishedAt/viewCount/title) - there's no computed "rating" to
 * sort blogs by, so no in-memory sort path is needed here.
 */
public final class BlogSortResolver {

    private BlogSortResolver() {
    }

    public static Sort resolve(String sortKey) {
        if (sortKey == null) {
            return defaultSort();
        }

        return switch (sortKey.trim().toLowerCase()) {
            case "latest" -> Sort.by(Sort.Direction.DESC, "publishedAt");
            case "oldest" -> Sort.by(Sort.Direction.ASC, "publishedAt");
            // "popular" and "mostViewed" are kept as distinct named options per
            // the storefront's sort vocabulary, but resolve to the same signal -
            // view count is the only popularity metric that actually exists.
            case "popular", "mostviewed" -> Sort.by(Sort.Direction.DESC, "viewCount");
            case "az" -> Sort.by(Sort.Direction.ASC, "title");
            case "za" -> Sort.by(Sort.Direction.DESC, "title");
            default -> defaultSort();
        };
    }

    private static Sort defaultSort() {
        return Sort.by(Sort.Direction.DESC, "publishedAt");
    }
}

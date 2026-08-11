package com.affiliate.service.util;

import org.springframework.data.domain.Sort;

/**
 * Translates the storefront's named sort options (e.g. "price-asc") into a
 * Spring Data Sort. Keeps the public API surface to a fixed, human-readable
 * vocabulary instead of exposing raw property,direction syntax to clients.
 */
public final class ProductSortResolver {

    private ProductSortResolver() {
    }

    public static Sort resolve(String sortKey) {
        if (sortKey == null) {
            return defaultSort();
        }

        return switch (sortKey.trim().toLowerCase()) {
            case "newest" -> Sort.by(Sort.Direction.DESC, "createdAt");
            // reviewCount is admin-set (see Product entity) - stands in for
            // real popularity/click analytics, which don't exist yet.
            case "popularity" -> Sort.by(Sort.Direction.DESC, "reviewCount").and(Sort.by(Sort.Direction.DESC, "rating"));
            case "rating" -> Sort.by(Sort.Direction.DESC, "rating");
            case "price-asc" -> Sort.by(Sort.Direction.ASC, "price");
            case "price-desc" -> Sort.by(Sort.Direction.DESC, "price");
            case "discount" -> Sort.by(Sort.Direction.DESC, "discountPercent");
            case "best-selling" -> Sort.by(Sort.Direction.DESC, "bestSeller").and(Sort.by(Sort.Direction.DESC, "reviewCount"));
            case "az" -> Sort.by(Sort.Direction.ASC, "name");
            case "za" -> Sort.by(Sort.Direction.DESC, "name");
            default -> defaultSort();
        };
    }

    private static Sort defaultSort() {
        return Sort.by(Sort.Direction.ASC, "displayOrder");
    }
}

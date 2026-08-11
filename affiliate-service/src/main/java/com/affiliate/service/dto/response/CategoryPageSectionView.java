package com.affiliate.service.dto.response;

import com.affiliate.service.entity.CategoryPageSectionType;

import java.util.List;

/**
 * Public, data-resolved rendering of one section - only the fields
 * relevant to sectionType are populated (see CategoryPageServiceImpl):
 * HERO_BANNER uses title/subtitle/imageUrl/ctaText/ctaLink; FEATURED_/
 * TRENDING_PRODUCTS use products; TOP_CATEGORIES uses categories;
 * POPULAR_BRANDS uses brands; LATEST_BLOGS/BUYING_GUIDES/COMPARISONS use
 * items; SEO_CONTENT uses content; FAQ uses faqs; PRODUCT_GRID carries no
 * data at all - it's a marker telling the frontend where to place the
 * independently-fetched product grid.
 */
public record CategoryPageSectionView(
        CategoryPageSectionType sectionType,
        int displayOrder,
        String title,
        String subtitle,
        String imageUrl,
        String ctaText,
        String ctaLink,
        String content,
        List<ProductResponse> products,
        List<StoreCategorySummary> categories,
        List<StoreBrandSummary> brands,
        List<StoreContentSummary> items,
        List<CategoryFaqResponse> faqs
) {
}

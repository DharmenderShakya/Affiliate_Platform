package com.affiliate.service.entity;

/**
 * Every section type the category page builder understands. PRODUCT_GRID
 * is the always-needed searchable/filterable/paginated product browsing
 * area - it's still just a section like any other (an admin decides where
 * in the page it goes), it just carries no embedded data of its own since
 * the frontend fetches it independently via /store/category/{slug}/products.
 */
public enum CategoryPageSectionType {
    HERO_BANNER,
    FEATURED_PRODUCTS,
    TRENDING_PRODUCTS,
    TOP_CATEGORIES,
    POPULAR_BRANDS,
    LATEST_BLOGS,
    BUYING_GUIDES,
    COMPARISONS,
    PRODUCT_GRID,
    SEO_CONTENT,
    FAQ
}

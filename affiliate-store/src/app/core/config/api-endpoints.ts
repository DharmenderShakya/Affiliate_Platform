/**
 * Central registry of REST resource paths exposed by affiliate-api.
 * Feature services build their URLs through ApiConfigService instead of
 * hardcoding paths, per the "no hardcoded URLs" project rule.
 *
 * affiliate-store only ever talks to unauthenticated, storefront-safe
 * endpoints - the admin-only CMS endpoints require a JWT the storefront
 * never has, so they are intentionally absent here.
 */
export const API_ENDPOINTS = {
  storeHome: 'store/home',
  storeProducts: 'store/products',
  storeCategories: 'store/categories',
  storeCategory: 'store/category',
  storeBrands: 'store/brands',
  categoryPages: 'category-pages',
  storeBuyingGuides: 'store/buying-guides',
  storeComparisons: 'store/comparisons',
  storeBlogs: 'store/blogs',
} as const;

export type ApiEndpointKey = keyof typeof API_ENDPOINTS;

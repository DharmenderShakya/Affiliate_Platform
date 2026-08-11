export type ProductStatusFilter = 'all' | 'active' | 'inactive';
export type ProductPublishedFilter = 'all' | 'published' | 'draft';
export type ProductFeaturedFilter = 'all' | 'featured' | 'not-featured';

/**
 * Filter criteria sent as query params to GET /products/search - unlike Category/Brand,
 * the backend does the filtering (see ProductController.search), so this isn't applied client-side.
 */
export interface ProductFilter {
  keyword: string;
  categoryId: string | 'all';
  brandId: string | 'all';
  status: ProductStatusFilter;
  published: ProductPublishedFilter;
  featured: ProductFeaturedFilter;
  minPrice: number | null;
  maxPrice: number | null;
}

export const DEFAULT_PRODUCT_FILTER: ProductFilter = {
  keyword: '',
  categoryId: 'all',
  brandId: 'all',
  status: 'all',
  published: 'all',
  featured: 'all',
  minPrice: null,
  maxPrice: null,
};

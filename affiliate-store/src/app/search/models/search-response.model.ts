import { Product } from '../../shared/models/product.model';
import { StoreBrandSummary } from '../../shared/models/store-brand-summary.model';
import { StoreCategorySummary } from '../../shared/models/store-category-summary.model';
import { StoreBlogSummary } from '../../pages/blog/models/store-blog-summary.model';
import { StoreBuyingGuideSummary } from '../../pages/buying-guide/models/store-buying-guide-summary.model';
import { StoreComparisonSummary } from '../../pages/comparison/models/store-comparison-summary.model';

/**
 * One content-type's slice of a search response. Mirrors the fields the UI
 * needs out of Spring Data's Page<T> (see PagedResponse) whether the group
 * came from a real paginated backend endpoint (products/blogs/comparisons/
 * buying guides) or a client-side paginated array (brands/categories, which
 * affiliate-api only exposes as flat unpaginated lists).
 */
export interface SearchResultGroup<T> {
  items: T[];
  totalElements: number;
  totalPages: number;
  page: number;
  size: number;
}

/**
 * Aggregated global search result. Each group is null when that content
 * type wasn't requested (single-type drill-down) or genuinely has zero
 * matches — the results UI only renders sections that are non-null.
 */
export interface SearchResponse {
  query: string;
  totalResults: number;
  products: SearchResultGroup<Product> | null;
  brands: SearchResultGroup<StoreBrandSummary> | null;
  categories: SearchResultGroup<StoreCategorySummary> | null;
  blogs: SearchResultGroup<StoreBlogSummary> | null;
  buyingGuides: SearchResultGroup<StoreBuyingGuideSummary> | null;
  comparisons: SearchResultGroup<StoreComparisonSummary> | null;
}

export function emptySearchResponse(query: string): SearchResponse {
  return {
    query,
    totalResults: 0,
    products: null,
    brands: null,
    categories: null,
    blogs: null,
    buyingGuides: null,
    comparisons: null,
  };
}

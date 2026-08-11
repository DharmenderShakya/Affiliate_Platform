import { SearchContentTypeFilter } from './search-result-type.model';

export interface SearchSortOption {
  value: string;
  label: string;
}

/**
 * Sort keys accepted by each backend endpoint the search page fans out to
 * (see StoreProductController#search, StoreBlogController#list,
 * StoreComparisonController#list, StoreBuyingGuideController#list) plus a
 * 'relevance' sentinel the UI understands but never sends to the backend.
 * Brands/categories are client-paginated flat lists, so their "sort" is
 * applied locally instead of as a query param.
 */
export const SEARCH_SORT_OPTIONS: Record<Exclude<SearchContentTypeFilter, 'all'>, SearchSortOption[]> = {
  products: [
    { value: 'relevance', label: 'Relevance' },
    { value: 'newest', label: 'Newest' },
    { value: 'popularity', label: 'Popularity' },
    { value: 'rating', label: 'Highest Rated' },
    { value: 'price-asc', label: 'Price: Low to High' },
    { value: 'price-desc', label: 'Price: High to Low' },
    { value: 'discount', label: 'Discount' },
    { value: 'best-selling', label: 'Best Selling' },
    { value: 'az', label: 'Name: A-Z' },
    { value: 'za', label: 'Name: Z-A' },
  ],
  brands: [
    { value: 'relevance', label: 'Relevance' },
    { value: 'popularity', label: 'Most Products' },
    { value: 'az', label: 'Name: A-Z' },
    { value: 'za', label: 'Name: Z-A' },
  ],
  categories: [
    { value: 'relevance', label: 'Relevance' },
    { value: 'popularity', label: 'Most Products' },
    { value: 'az', label: 'Name: A-Z' },
    { value: 'za', label: 'Name: Z-A' },
  ],
  blogs: [
    { value: 'relevance', label: 'Relevance' },
    { value: 'latest', label: 'Latest' },
    { value: 'oldest', label: 'Oldest' },
    { value: 'popular', label: 'Popular' },
    { value: 'mostViewed', label: 'Most Viewed' },
    { value: 'az', label: 'Name: A-Z' },
    { value: 'za', label: 'Name: Z-A' },
  ],
  'buying-guides': [
    { value: 'relevance', label: 'Relevance' },
    { value: 'newest', label: 'Newest' },
    { value: 'popularity', label: 'Most Popular' },
    { value: 'rating', label: 'Highest Rated' },
    { value: 'az', label: 'Name: A-Z' },
    { value: 'za', label: 'Name: Z-A' },
  ],
  comparisons: [
    { value: 'relevance', label: 'Relevance' },
    { value: 'newest', label: 'Newest' },
    { value: 'popularity', label: 'Most Popular' },
    { value: 'rating', label: 'Highest Rated' },
    { value: 'az', label: 'Name: A-Z' },
    { value: 'za', label: 'Name: Z-A' },
  ],
};

export interface SortOption {
  value: string;
  label: string;
}

/** Mirrors the named sort keys ProductSortResolver understands on the backend. */
export const PRODUCT_SORT_OPTIONS: SortOption[] = [
  { value: 'newest', label: 'Newest' },
  { value: 'popularity', label: 'Popularity' },
  { value: 'rating', label: 'Highest Rated' },
  { value: 'price-asc', label: 'Price: Low to High' },
  { value: 'price-desc', label: 'Price: High to Low' },
  { value: 'discount', label: 'Discount' },
  { value: 'best-selling', label: 'Best Selling' },
  { value: 'az', label: 'Name: A-Z' },
  { value: 'za', label: 'Name: Z-A' },
];

export const DEFAULT_SORT = 'newest';

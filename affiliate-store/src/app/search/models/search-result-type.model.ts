/** The six content types a global search result (or suggestion) can belong to. */
export type SearchResultType = 'PRODUCT' | 'BRAND' | 'CATEGORY' | 'BLOG' | 'BUYING_GUIDE' | 'COMPARISON';

/** URL-friendly `type` query param values — 'all' plus one slug per SearchResultType. */
export type SearchContentTypeFilter = 'all' | 'products' | 'brands' | 'categories' | 'blogs' | 'buying-guides' | 'comparisons';

export interface ContentTypeOption {
  value: SearchContentTypeFilter;
  label: string;
  icon: string;
}

/** Drives the "All / Products / Brands / ..." tab strip — order matches the spec's Content Type Filter list. */
export const CONTENT_TYPE_OPTIONS: ContentTypeOption[] = [
  { value: 'all', label: 'All', icon: 'bi-grid' },
  { value: 'products', label: 'Products', icon: 'bi-box-seam' },
  { value: 'brands', label: 'Brands', icon: 'bi-shop' },
  { value: 'categories', label: 'Categories', icon: 'bi-tags' },
  { value: 'blogs', label: 'Blogs', icon: 'bi-journal-text' },
  { value: 'buying-guides', label: 'Buying Guides', icon: 'bi-journal-richtext' },
  { value: 'comparisons', label: 'Comparisons', icon: 'bi-bar-chart-line' },
];

export const SEARCH_TYPE_ICONS: Record<SearchResultType, string> = {
  PRODUCT: 'bi-box-seam',
  BRAND: 'bi-shop',
  CATEGORY: 'bi-tags',
  BLOG: 'bi-journal-text',
  BUYING_GUIDE: 'bi-journal-richtext',
  COMPARISON: 'bi-bar-chart-line',
};

export const SEARCH_TYPE_LABELS: Record<SearchResultType, string> = {
  PRODUCT: 'Product',
  BRAND: 'Brand',
  CATEGORY: 'Category',
  BLOG: 'Blog',
  BUYING_GUIDE: 'Buying Guide',
  COMPARISON: 'Comparison',
};

/** Maps a SearchResultType to its `type` query param slug (the inverse of CONTENT_TYPE_OPTIONS). */
export const SEARCH_TYPE_TO_FILTER: Record<SearchResultType, SearchContentTypeFilter> = {
  PRODUCT: 'products',
  BRAND: 'brands',
  CATEGORY: 'categories',
  BLOG: 'blogs',
  BUYING_GUIDE: 'buying-guides',
  COMPARISON: 'comparisons',
};

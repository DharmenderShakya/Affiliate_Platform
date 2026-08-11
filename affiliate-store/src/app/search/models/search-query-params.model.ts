import { Availability } from '../../pages/product-list/models/product-filter.model';
import { SearchContentTypeFilter } from './search-result-type.model';

/**
 * Full filter/sort/page state for the global search page. Doubles as the
 * shape kept in the URL's query params (?q=&type=&category=&...), so the
 * page is bookmarkable/shareable and survives a refresh — same pattern as
 * ProductListingPageBase's ProductFilter.
 */
export interface SearchQueryParams {
  q: string;
  type: SearchContentTypeFilter;
  category?: string;
  brand?: string;
  minPrice?: number;
  maxPrice?: number;
  rating?: number;
  availability?: Availability;
  discount?: boolean;
  sort: string;
  page: number;
  size: number;
}

/** Sentinel sort value meaning "no explicit sort — let each backend's default ordering apply". */
export const DEFAULT_SEARCH_SORT = 'relevance';
export const DEFAULT_SEARCH_PAGE_SIZE = 20;
/** How many items per content-type group are fetched in the "All" aggregate view. */
export const SEARCH_PREVIEW_SIZE = 6;

export function createDefaultSearchQueryParams(): SearchQueryParams {
  return { q: '', type: 'all', sort: DEFAULT_SEARCH_SORT, page: 0, size: DEFAULT_SEARCH_PAGE_SIZE };
}

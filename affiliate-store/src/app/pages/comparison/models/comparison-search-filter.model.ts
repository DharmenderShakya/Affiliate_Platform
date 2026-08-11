/** Filter/sort/page state for the comparison listing - kept in the URL's query params so the page is bookmarkable/shareable. */
export interface ComparisonSearchFilter {
  search?: string;
  category?: string;
  brand?: string;
  sort?: string;
  page: number;
  size: number;
}

export const COMPARISON_PAGE_SIZE = 12;

export function createDefaultComparisonFilter(): ComparisonSearchFilter {
  return { page: 0, size: COMPARISON_PAGE_SIZE };
}

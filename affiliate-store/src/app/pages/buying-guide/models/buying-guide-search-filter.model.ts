/** Filter/sort/page state for the buying guide listing - kept in the URL's query params so the page is bookmarkable/shareable. */
export interface BuyingGuideSearchFilter {
  search?: string;
  category?: string;
  sort?: string;
  page: number;
  size: number;
}

export const BUYING_GUIDE_PAGE_SIZE = 12;

export function createDefaultBuyingGuideFilter(): BuyingGuideSearchFilter {
  return { page: 0, size: BUYING_GUIDE_PAGE_SIZE };
}

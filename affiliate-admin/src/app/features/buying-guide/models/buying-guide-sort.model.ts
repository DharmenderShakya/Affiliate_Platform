export type BuyingGuideSortField = 'title' | 'createdAt' | 'publishedAt' | 'viewCount';
export type SortDirection = 'asc' | 'desc';

export interface BuyingGuideSort {
  field: BuyingGuideSortField;
  direction: SortDirection;
}

export const DEFAULT_BUYING_GUIDE_SORT: BuyingGuideSort = {
  field: 'createdAt',
  direction: 'desc',
};

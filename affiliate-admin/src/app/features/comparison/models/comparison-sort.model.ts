export type ComparisonSortField = 'title' | 'createdAt' | 'publishedAt' | 'viewCount';
export type SortDirection = 'asc' | 'desc';

export interface ComparisonSort {
  field: ComparisonSortField;
  direction: SortDirection;
}

export const DEFAULT_COMPARISON_SORT: ComparisonSort = {
  field: 'createdAt',
  direction: 'desc',
};

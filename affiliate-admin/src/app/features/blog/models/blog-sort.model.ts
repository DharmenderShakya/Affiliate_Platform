export type BlogSortField = 'title' | 'createdAt' | 'publishedAt' | 'viewCount';
export type SortDirection = 'asc' | 'desc';

export interface BlogSort {
  field: BlogSortField;
  direction: SortDirection;
}

export const DEFAULT_BLOG_SORT: BlogSort = {
  field: 'createdAt',
  direction: 'desc',
};

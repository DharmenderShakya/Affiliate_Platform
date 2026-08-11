export type CategorySortField = 'name' | 'slug' | 'displayOrder' | 'createdAt';
export type SortDirection = 'asc' | 'desc';

export interface CategorySort {
  field: CategorySortField;
  direction: SortDirection;
}

export const DEFAULT_CATEGORY_SORT: CategorySort = {
  field: 'displayOrder',
  direction: 'asc',
};

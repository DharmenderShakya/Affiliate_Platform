export type CategoryStatusFilter = 'all' | 'active' | 'inactive';

/** Client-side filter criteria applied to the flat category list (the backend has no query params for these). */
export interface CategoryFilter {
  search: string;
  status: CategoryStatusFilter;
  parentId: string | 'all';
}

export const DEFAULT_CATEGORY_FILTER: CategoryFilter = {
  search: '',
  status: 'all',
  parentId: 'all',
};

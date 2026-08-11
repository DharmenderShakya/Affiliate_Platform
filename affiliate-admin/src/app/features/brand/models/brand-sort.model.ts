export type BrandSortField = 'name' | 'slug' | 'displayOrder' | 'createdAt';
export type SortDirection = 'asc' | 'desc';

export interface BrandSort {
  field: BrandSortField;
  direction: SortDirection;
}

export const DEFAULT_BRAND_SORT: BrandSort = {
  field: 'displayOrder',
  direction: 'asc',
};

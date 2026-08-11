export type ProductSortField = 'name' | 'price' | 'rating' | 'displayOrder' | 'createdAt';
export type SortDirection = 'asc' | 'desc';

export interface ProductSort {
  field: ProductSortField;
  direction: SortDirection;
}

/** Matches the backend's @PageableDefault(sort = "displayOrder") on GET /products and /products/search. */
export const DEFAULT_PRODUCT_SORT: ProductSort = {
  field: 'displayOrder',
  direction: 'asc',
};

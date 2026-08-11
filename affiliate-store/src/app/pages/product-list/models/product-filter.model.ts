export type Availability = 'in_stock' | 'out_of_stock';

/**
 * Full filter/sort/page state for a product listing. Doubles as the
 * shape kept in the URL's query params, so every listing page is
 * bookmarkable/shareable and survives a refresh.
 */
export interface ProductFilter {
  search?: string;
  category?: string;
  brand?: string;
  minPrice?: number;
  maxPrice?: number;
  rating?: number;
  availability?: Availability;
  discount?: boolean;
  featured?: boolean;
  trending?: boolean;
  bestSeller?: boolean;
  sort?: string;
  page: number;
  size: number;
}

export const DEFAULT_PAGE_SIZE = 24;

export function createDefaultFilter(): ProductFilter {
  return { page: 0, size: DEFAULT_PAGE_SIZE };
}

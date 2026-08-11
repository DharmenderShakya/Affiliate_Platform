export type Availability = 'in_stock' | 'out_of_stock';

/**
 * Filter/sort/page state for the category page's product grid. Category
 * itself is fixed by the route (:slug), so unlike product-list's
 * ProductFilter this has no `category` field - Sub Category narrowing is
 * handled by navigating to that sub-category's own page instead (see
 * SubcategoryFilterComponent), since every sub-category is just another
 * category with its own dynamic page.
 */
export interface CategoryProductFilter {
  search?: string;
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

export const CATEGORY_PAGE_SIZE = 12;

export function createDefaultCategoryProductFilter(): CategoryProductFilter {
  return { page: 0, size: CATEGORY_PAGE_SIZE };
}

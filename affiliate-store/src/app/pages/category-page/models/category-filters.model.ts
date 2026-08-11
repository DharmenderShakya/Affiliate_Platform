import { StoreBrandSummary } from '../../../shared/models/store-brand-summary.model';
import { StoreCategorySummary } from '../../../shared/models/store-category-summary.model';

/** Mirrors affiliate-api's CategoryFiltersResponse - scopes the filter sidebar to what this category actually has. */
export interface CategoryFilters {
  brands: StoreBrandSummary[];
  minPrice: number | null;
  maxPrice: number | null;
  subCategories: StoreCategorySummary[];
}

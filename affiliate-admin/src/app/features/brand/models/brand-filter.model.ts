export type BrandStatusFilter = 'all' | 'active' | 'inactive';

/** Client-side filter criteria applied to the flat brand list (the backend has no query params for these). */
export interface BrandFilter {
  search: string;
  status: BrandStatusFilter;
}

export const DEFAULT_BRAND_FILTER: BrandFilter = {
  search: '',
  status: 'all',
};

import { Product } from '../../../shared/models/product.model';
import { StoreBrandSummary } from '../../../shared/models/store-brand-summary.model';
import { StoreCategorySummary } from '../../../shared/models/store-category-summary.model';
import { StoreContentSummary } from '../../../shared/models/store-content-summary.model';
import { Banner } from './banner.model';

/** Mirrors affiliate-api's StoreHomeResponse — the full payload for GET /store/home. */
export interface StoreHomeResponse {
  banners: Banner[];
  featuredCategories: StoreCategorySummary[];
  featuredProducts: Product[];
  trendingProducts: Product[];
  topCategories: StoreCategorySummary[];
  popularBrands: StoreBrandSummary[];
  latestBlogs: StoreContentSummary[];
  buyingGuides: StoreContentSummary[];
  comparisons: StoreContentSummary[];
}

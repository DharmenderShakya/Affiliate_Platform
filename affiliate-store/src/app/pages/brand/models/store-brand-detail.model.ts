import { Product } from '../../../shared/models/product.model';
import { ProsConsItem } from '../../../shared/models/pros-cons-item.model';
import { StoreBrandSummary } from '../../../shared/models/store-brand-summary.model';
import { StoreCategorySummary } from '../../../shared/models/store-category-summary.model';
import { Brand } from './brand.model';
import { BrandExpertReview } from './brand-expert-review.model';

/** Mirrors affiliate-api's StoreBrandDetailResponse — the payload for GET /store/brands/{slug}. */
export interface StoreBrandDetail {
  brand: Brand;
  productCount: number;
  categories: StoreCategorySummary[];
  featuredProducts: Product[];
  latestProducts: Product[];
  bestSellingProducts: Product[];
  topRatedProducts: Product[];
  prosAndCons: ProsConsItem[];
  expertReview: BrandExpertReview | null;
  relatedBrands: StoreBrandSummary[];
}

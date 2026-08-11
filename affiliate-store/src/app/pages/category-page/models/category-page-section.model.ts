import { FaqItem } from '../../../shared/models/faq-item.model';
import { Product } from '../../../shared/models/product.model';
import { StoreBrandSummary } from '../../../shared/models/store-brand-summary.model';
import { StoreCategorySummary } from '../../../shared/models/store-category-summary.model';
import { StoreContentSummary } from '../../../shared/models/store-content-summary.model';

/**
 * Mirrors affiliate-api's CategoryPageSectionType. Kept as a plain string
 * union (not hardcoded per-category data) - the backend is free to add new
 * types; the renderer's default case skips anything it doesn't recognise
 * instead of crashing, so the frontend never needs a redeploy purely to
 * stay in sync with new section types.
 */
export type CategoryPageSectionType =
  | 'HERO_BANNER'
  | 'FEATURED_PRODUCTS'
  | 'TRENDING_PRODUCTS'
  | 'TOP_CATEGORIES'
  | 'POPULAR_BRANDS'
  | 'LATEST_BLOGS'
  | 'BUYING_GUIDES'
  | 'COMPARISONS'
  | 'PRODUCT_GRID'
  | 'SEO_CONTENT'
  | 'FAQ';

/**
 * Mirrors affiliate-api's CategoryPageSectionView - a single flat shape for
 * every section type. Only the fields relevant to sectionType are
 * populated; see CategoryPageServiceImpl on the backend for which.
 */
export interface CategoryPageSectionView {
  sectionType: CategoryPageSectionType;
  displayOrder: number;
  title: string | null;
  subtitle: string | null;
  imageUrl: string | null;
  ctaText: string | null;
  ctaLink: string | null;
  content: string | null;
  products: Product[];
  categories: StoreCategorySummary[];
  brands: StoreBrandSummary[];
  items: StoreContentSummary[];
  faqs: FaqItem[];
}

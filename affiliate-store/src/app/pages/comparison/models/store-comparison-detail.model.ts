import { FaqItem } from '../../../shared/models/faq-item.model';
import { Product } from '../../../shared/models/product.model';
import { StoreCategorySummary } from '../../../shared/models/store-category-summary.model';
import { ComparisonAttribute } from './comparison-attribute.model';
import { ComparisonProductView } from './comparison-product-view.model';
import { ComparisonSection } from './comparison-section.model';
import { ComparisonWinner } from './comparison-winner.model';

export interface ComparisonTag {
  id: string;
  name: string;
  slug: string;
}

/** Mirrors affiliate-api's StoreComparisonDetailResponse - the whole comparison detail page in one call. */
export interface StoreComparisonDetail {
  id: string;
  title: string;
  slug: string;
  excerpt: string | null;
  content: string;
  featuredImageUrl: string | null;
  categoryId: string | null;
  categoryName: string | null;
  categorySlug: string | null;
  authorName: string | null;
  tags: ComparisonTag[];
  sections: ComparisonSection[];
  products: ComparisonProductView[];
  attributes: ComparisonAttribute[];
  winner: ComparisonWinner;
  faqs: FaqItem[];
  relatedProducts: Product[];
  relatedCategories: StoreCategorySummary[];
  publishedAt: string | null;
  updatedAt: string;
  readingTimeMinutes: number;
  viewCount: number;
}

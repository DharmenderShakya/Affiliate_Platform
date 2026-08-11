import { FaqItem } from '../../../shared/models/faq-item.model';
import { Product } from '../../../shared/models/product.model';
import { StoreCategorySummary } from '../../../shared/models/store-category-summary.model';
import { BuyingGuideExpertReview } from './buying-guide-expert-review.model';
import { BuyingGuideProductView } from './buying-guide-product-view.model';
import { BuyingGuideSection } from './buying-guide-section.model';

export interface BuyingGuideTag {
  id: string;
  name: string;
  slug: string;
}

/** Mirrors affiliate-api's StoreBuyingGuideDetailResponse - the whole guide detail page in one call. */
export interface StoreBuyingGuideDetail {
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
  tags: BuyingGuideTag[];
  sections: BuyingGuideSection[];
  products: BuyingGuideProductView[];
  faqs: FaqItem[];
  expertReview: BuyingGuideExpertReview | null;
  relatedProducts: Product[];
  relatedCategories: StoreCategorySummary[];
  publishedAt: string | null;
  updatedAt: string;
  readingTimeMinutes: number;
  viewCount: number;
}

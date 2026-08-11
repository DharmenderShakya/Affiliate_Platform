import { FaqItem } from '../../../shared/models/faq-item.model';
import { Product } from '../../../shared/models/product.model';
import { StoreCategorySummary } from '../../../shared/models/store-category-summary.model';
import { BlogTagRef } from './blog-tag-ref.model';

/** Mirrors affiliate-api's StoreBlogDetailResponse - the whole blog article detail page in one call. */
export interface StoreBlogDetail {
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
  tags: BlogTagRef[];
  faqs: FaqItem[];
  relatedProducts: Product[];
  relatedCategories: StoreCategorySummary[];
  publishedAt: string | null;
  updatedAt: string;
  readingTimeMinutes: number;
  viewCount: number;
}

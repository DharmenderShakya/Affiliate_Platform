import { StoreComparisonProductBrief } from './store-comparison-product-brief.model';

/** Mirrors affiliate-api's StoreComparisonSummary - the listing card shape. rating is computed at read time (average of compared products' ratings), not stored. */
export interface StoreComparisonSummary {
  id: string;
  title: string;
  slug: string;
  excerpt: string | null;
  featuredImageUrl: string | null;
  categoryId: string | null;
  categoryName: string | null;
  categorySlug: string | null;
  authorName: string | null;
  publishedAt: string | null;
  updatedAt: string;
  readingTimeMinutes: number;
  products: StoreComparisonProductBrief[];
  rating: number | null;
  featured: boolean;
}

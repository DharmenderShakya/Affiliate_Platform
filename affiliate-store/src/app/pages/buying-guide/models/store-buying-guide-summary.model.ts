/** Mirrors affiliate-api's StoreBuyingGuideSummary - the listing card shape. rating is a computed average of recommended products' ratings, not admin-set. */
export interface StoreBuyingGuideSummary {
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
  productCount: number;
  rating: number | null;
  featured: boolean;
}

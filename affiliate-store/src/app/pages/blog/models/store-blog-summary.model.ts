import { BlogTagRef } from './blog-tag-ref.model';

/** Mirrors affiliate-api's StoreBlogSummary - the listing/card shape. */
export interface StoreBlogSummary {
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
  tags: BlogTagRef[];
  featured: boolean;
}

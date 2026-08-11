/** Mirrors affiliate-api's StoreContentSummary — shared preview shape for blogs, buying guides, and comparisons. */
export interface StoreContentSummary {
  id: string;
  title: string;
  slug: string;
  excerpt: string | null;
  imageUrl: string | null;
  publishedAt: string | null;
}

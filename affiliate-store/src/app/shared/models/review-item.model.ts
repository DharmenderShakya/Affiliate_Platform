/**
 * Shared shape — mirrors both affiliate-api's ProductReviewResponse and
 * BrandReviewResponse (identical fields). Admin-curated — see backend for
 * why there's no public submission flow yet.
 */
export interface ReviewItem {
  id: string;
  reviewerName: string;
  rating: number;
  title: string | null;
  body: string;
  active: boolean;
  createdAt: string;
}

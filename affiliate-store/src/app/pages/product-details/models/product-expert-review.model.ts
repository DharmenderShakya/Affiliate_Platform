/** Mirrors affiliate-api's ProductExpertReviewResponse. */
export interface ProductExpertReview {
  id: string;
  overview: string;
  performance: string | null;
  comfort: string | null;
  design: string | null;
  buildQuality: string | null;
  whoShouldBuy: string | null;
  whoShouldAvoid: string | null;
  finalVerdict: string;
}

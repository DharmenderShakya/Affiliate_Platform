/** Mirrors affiliate-api's BuyingGuideExpertReviewResponse - one structured, admin-written verdict per guide. */
export interface BuyingGuideExpertReview {
  id: string;
  overview: string;
  performance: string | null;
  comfort: string | null;
  durability: string | null;
  value: string | null;
  whoShouldBuy: string | null;
  whoShouldAvoid: string | null;
  finalVerdict: string;
}

/** Mirrors affiliate-api's BrandExpertReviewResponse. */
export interface BrandExpertReview {
  id: string;
  overview: string;
  productQuality: string | null;
  customerService: string | null;
  reputation: string | null;
  valueForMoney: string | null;
  whoShouldBuy: string | null;
  whoShouldAvoid: string | null;
  finalVerdict: string;
}

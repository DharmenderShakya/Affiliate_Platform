/**
 * Client-side view model for the Score Card - NOT a backend DTO. The backend tracks no
 * per-category scoring (comfort/performance/durability/etc.) for compared products, only each
 * product's overall catalog `rating` (0-5, from the Product module) and its price. This shape
 * is assembled in the browser from ComparisonProduct + a per-product Product lookup so the
 * score card can render Bootstrap progress bars without inventing data the API doesn't have.
 */
export interface ComparisonScore {
  comparisonProductId: string;
  productId: string;
  productName: string;
  productImageUrl: string | null;
  highlightLabel: string | null;
  rating: number | null;
  ratingPercent: number;
  price: number;
  isBestPrice: boolean;
  isTopRated: boolean;
}

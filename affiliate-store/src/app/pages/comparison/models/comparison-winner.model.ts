/**
 * Mirrors affiliate-api's ComparisonWinnerResponse - algorithmically
 * determined (highest-rated compared product; ties broken by lowest
 * effective price), with a plain-language reason composed from the actual
 * rating/price data. Not AI-generated. comparisonProductId/productId are
 * null when no compared product has a rating yet.
 */
export interface ComparisonWinner {
  comparisonProductId: string | null;
  productId: string | null;
  productName: string | null;
  rating: number | null;
  price: number | null;
  reason: string;
}

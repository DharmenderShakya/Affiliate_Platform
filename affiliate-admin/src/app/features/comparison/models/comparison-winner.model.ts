/**
 * Algorithmically-determined winner recommendation (GET /comparisons/{id}/winner): highest-rated
 * compared product, ties broken by lowest effective price then display order. Not user-selectable -
 * there is no write endpoint for the winner. `reason` is a plain-language justification composed
 * server-side from the actual rating/price data (not AI-generated).
 */
export interface ComparisonWinner {
  comparisonProductId: string | null;
  productId: string | null;
  productName: string | null;
  rating: number | null;
  price: number | null;
  reason: string;
}

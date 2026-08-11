/** Mirrors affiliate-api's StoreComparisonProductBrief - lightweight compared-product preview for the listing card. */
export interface StoreComparisonProductBrief {
  productId: string;
  name: string;
  slug: string;
  imageUrl: string | null;
}

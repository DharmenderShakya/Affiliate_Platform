/** Mirrors affiliate-api's StoreBrandSummary. */
export interface StoreBrandSummary {
  id: string;
  name: string;
  slug: string;
  logoUrl: string | null;
  productCount: number;
}

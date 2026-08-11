/** Mirrors affiliate-api's BrandResponse. */
export interface Brand {
  id: string;
  name: string;
  slug: string;
  description: string | null;
  logoUrl: string | null;
  bannerUrl: string | null;
  websiteUrl: string | null;
  country: string | null;
  foundedYear: number | null;
  headquarters: string | null;
  rating: number | null;
  reviewCount: number;
  displayOrder: number;
  active: boolean;
  createdAt: string;
  updatedAt: string;
}

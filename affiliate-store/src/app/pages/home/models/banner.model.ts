/** Mirrors affiliate-api's BannerResponse. */
export interface Banner {
  id: string;
  title: string;
  subtitle: string | null;
  imageUrl: string;
  ctaText: string | null;
  ctaLink: string | null;
  displayOrder: number;
  active: boolean;
}

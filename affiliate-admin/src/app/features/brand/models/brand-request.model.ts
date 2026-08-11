/** Payload shape for POST/PUT /brands - mirrors the backend's BrandRequest record. */
export interface BrandRequest {
  name: string;
  slug?: string;
  description?: string;
  logoUrl?: string;
  bannerUrl?: string;
  websiteUrl?: string;
  displayOrder?: number;
  active?: boolean;
}

/** Payload shape for POST/PUT /products - mirrors the backend's ProductRequest record. */
export interface ProductRequest {
  name: string;
  slug?: string;
  shortDescription?: string;
  description?: string;
  sku?: string;
  price: number;
  discountPrice?: number;
  affiliateUrl: string;
  imageUrl?: string;
  categoryId?: string | null;
  brandId?: string | null;
  rating?: number;
  displayOrder?: number;
  active?: boolean;
  featured?: boolean;
}

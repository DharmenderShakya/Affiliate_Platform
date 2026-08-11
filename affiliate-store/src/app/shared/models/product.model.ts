/** Mirrors affiliate-api's ProductResponse. Storefront reads only ever return active + published products. */
export interface Product {
  id: string;
  name: string;
  slug: string;
  shortDescription: string | null;
  description: string | null;
  sku: string | null;
  price: number;
  discountPrice: number | null;
  discountPercent: number;
  affiliateUrl: string;
  affiliateStoreName: string | null;
  imageUrl: string | null;
  categoryId: string | null;
  categoryName: string | null;
  brandId: string | null;
  brandName: string | null;
  rating: number | null;
  reviewCount: number;
  displayOrder: number;
  active: boolean;
  featured: boolean;
  bestSeller: boolean;
  trending: boolean;
  published: boolean;
  createdAt: string;
  updatedAt: string;
}

/** Domain model used throughout the Product feature's components/pages. */
export interface Product {
  id: string;
  name: string;
  slug: string;
  shortDescription: string | null;
  description: string | null;
  sku: string | null;
  price: number;
  discountPrice: number | null;
  affiliateUrl: string;
  imageUrl: string | null;
  categoryId: string | null;
  categoryName: string | null;
  brandId: string | null;
  brandName: string | null;
  rating: number | null;
  displayOrder: number;
  active: boolean;
  featured: boolean;
  published: boolean;
  createdAt: string;
  updatedAt: string;
}

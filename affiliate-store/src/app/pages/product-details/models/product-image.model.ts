/** Mirrors affiliate-api's ProductImageResponse. */
export interface ProductImage {
  id: string;
  productId: string;
  imageUrl: string;
  altText: string | null;
  displayOrder: number;
  primary: boolean;
}

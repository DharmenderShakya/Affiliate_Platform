/** Mirrors affiliate-api's ProductAttributeResponse — powers the "Key Features" highlight cards. */
export interface ProductAttribute {
  id: string;
  productId: string;
  name: string;
  value: string;
  displayOrder: number;
}

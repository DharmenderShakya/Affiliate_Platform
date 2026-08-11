import { Product } from '../../shared/models/product.model';

/** A wishlisted product. Wraps the existing Product model rather than duplicating its fields. */
export interface WishlistItem {
  product: Product;
  addedAt: string;
}

import { Product } from '../../shared/models/product.model';

/**
 * A product queued for comparison. Wraps the existing Product model for the
 * lightweight card/button state; the /compare page separately fetches each
 * item's full StoreProductDetail (specs/pros-cons/features) by slug to
 * build the comparison table, bounded to MAX_COMPARE_PRODUCTS requests.
 */
export interface CompareItem {
  product: Product;
  addedAt: string;
}

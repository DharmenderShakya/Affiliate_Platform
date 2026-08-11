import { Product } from '../../../shared/models/product.model';
import { ProsConsItem } from '../../../shared/models/pros-cons-item.model';
import { BuyingGuideProductBadge } from './buying-guide-product-badge.model';

/**
 * Mirrors affiliate-api's BuyingGuideProductView - combines the guide-
 * specific recommendation fields (rank via displayOrder, badge, editorScore,
 * bestFor, keyFeature, note) with the product's own full commerce data and
 * its independently-managed pros/cons.
 */
export interface BuyingGuideProductView {
  id: string;
  displayOrder: number;
  recommendationLabel: string | null;
  note: string | null;
  badge: BuyingGuideProductBadge | null;
  editorScore: number | null;
  bestFor: string | null;
  keyFeature: string | null;
  product: Product;
  prosAndCons: ProsConsItem[];
}

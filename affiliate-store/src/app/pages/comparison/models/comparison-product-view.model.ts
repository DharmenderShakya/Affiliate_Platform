import { Product } from '../../../shared/models/product.model';
import { ProsConsItem } from '../../../shared/models/pros-cons-item.model';
import { ComparisonProductBadge } from './comparison-product-badge.model';

/**
 * Mirrors affiliate-api's ComparisonProductView - combines the comparison-
 * specific fields (highlightLabel, note, badge, the six scores) with the
 * product's own full commerce data and its independently-managed pros/cons.
 */
export interface ComparisonProductView {
  id: string;
  displayOrder: number;
  highlightLabel: string | null;
  note: string | null;
  badge: ComparisonProductBadge | null;
  overallScore: number | null;
  performanceScore: number | null;
  comfortScore: number | null;
  durabilityScore: number | null;
  designScore: number | null;
  valueScore: number | null;
  product: Product;
  prosAndCons: ProsConsItem[];
}

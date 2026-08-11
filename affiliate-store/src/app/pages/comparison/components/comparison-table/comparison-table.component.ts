import { ChangeDetectionStrategy, Component, Input } from '@angular/core';
import { ComparisonAttribute } from '../../models/comparison-attribute.model';
import { ComparisonProductView } from '../../models/comparison-product-view.model';

/**
 * Fully dynamic comparison table: columns are the compared products (any
 * count, not hardcoded to 2), and the attribute rows (Material, Weight,
 * Comfort, ...) come entirely from the backend's `attributes` list - no
 * category-specific field name is ever hardcoded here. Only Product Image/
 * Name/Price/Rating/Overall Score/Affiliate Link are fixed rows, since
 * those are structural product fields rather than admin-authored attributes.
 */
@Component({
  selector: 'app-comparison-table',
  templateUrl: './comparison-table.component.html',
  styleUrl: './comparison-table.component.scss',
  standalone: false,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ComparisonTableComponent {
  @Input() products: ComparisonProductView[] = [];
  @Input() attributes: ComparisonAttribute[] = [];

  trackByProductId(_index: number, view: ComparisonProductView): string {
    return view.id;
  }

  trackByAttributeId(_index: number, attribute: ComparisonAttribute): string {
    return attribute.id;
  }

  valueFor(attribute: ComparisonAttribute, view: ComparisonProductView): string {
    return attribute.values.find((value) => value.comparisonProductId === view.id)?.value ?? '—';
  }

  hasDiscount(view: ComparisonProductView): boolean {
    return view.product.discountPercent > 0;
  }
}

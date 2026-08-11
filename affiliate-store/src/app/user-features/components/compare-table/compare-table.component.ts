import { ChangeDetectionStrategy, Component, EventEmitter, Input, Output } from '@angular/core';
import { ProsConsItem } from '../../../shared/models/pros-cons-item.model';
import { StoreProductDetail } from '../../../pages/product-details/models/store-product-detail.model';

/**
 * Products are columns, attributes are rows — the standard comparison-table
 * layout. Specifications are rendered as one row per distinct spec name
 * found across the compared products (union, first-seen order), each cell
 * showing that product's value or "—" when it doesn't have that spec.
 * Nothing here is hardcoded to any category (no "Battery"/"RAM"/etc.) — the
 * row set is entirely derived from whatever affiliate-api actually returned.
 */
@Component({
  selector: 'app-compare-table',
  templateUrl: './compare-table.component.html',
  styleUrl: './compare-table.component.scss',
  standalone: false,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class CompareTableComponent {
  @Input({ required: true }) products: StoreProductDetail[] = [];
  @Output() removed = new EventEmitter<string>();

  get specNames(): string[] {
    const displayOrderByName = new Map<string, number>();
    for (const detail of this.products) {
      for (const spec of detail.specifications) {
        if (!displayOrderByName.has(spec.name)) {
          displayOrderByName.set(spec.name, spec.displayOrder);
        }
      }
    }
    return [...displayOrderByName.entries()].sort((a, b) => a[1] - b[1]).map(([name]) => name);
  }

  specValue(detail: StoreProductDetail, name: string): string | null {
    return detail.specifications.find((spec) => spec.name === name)?.value ?? null;
  }

  pros(detail: StoreProductDetail): ProsConsItem[] {
    return detail.prosAndCons.filter((item) => item.type === 'PRO');
  }

  cons(detail: StoreProductDetail): ProsConsItem[] {
    return detail.prosAndCons.filter((item) => item.type === 'CON');
  }

  trackByProductId(_index: number, detail: StoreProductDetail): string {
    return detail.product.id;
  }

  trackByName(_index: number, name: string): string {
    return name;
  }
}

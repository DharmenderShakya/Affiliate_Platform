import { ChangeDetectionStrategy, Component, EventEmitter, Input, Output } from '@angular/core';
import { StoreBrandSummary } from '../../../../shared/models/store-brand-summary.model';
import { StoreCategorySummary } from '../../../../shared/models/store-category-summary.model';
import { ProductFilter } from '../../models/product-filter.model';

export interface FilterChip {
  key: keyof ProductFilter;
  label: string;
}

/** Filter keys eligible to appear as a removable chip — page/size/sort/search are controlled elsewhere in the UI. */
const CHIP_KEYS: Array<keyof ProductFilter> = [
  'category',
  'brand',
  'minPrice',
  'maxPrice',
  'rating',
  'availability',
  'discount',
  'featured',
  'trending',
  'bestSeller',
];

@Component({
  selector: 'app-applied-filter-chips',
  templateUrl: './applied-filter-chips.component.html',
  styleUrl: './applied-filter-chips.component.scss',
  standalone: false,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class AppliedFilterChipsComponent {
  @Input() filter: ProductFilter = { page: 0, size: 24 };
  @Input() categories: StoreCategorySummary[] = [];
  @Input() brands: StoreBrandSummary[] = [];
  @Output() removeFilter = new EventEmitter<keyof ProductFilter>();

  get chips(): FilterChip[] {
    return CHIP_KEYS.filter((key) => this.filter[key] !== undefined && this.filter[key] !== null).map((key) => ({
      key,
      label: this.labelFor(key),
    }));
  }

  remove(key: keyof ProductFilter): void {
    this.removeFilter.emit(key);
  }

  private labelFor(key: keyof ProductFilter): string {
    switch (key) {
      case 'category':
        return this.categories.find((c) => c.slug === this.filter.category)?.name ?? String(this.filter.category);
      case 'brand':
        return this.brands.find((b) => b.slug === this.filter.brand)?.name ?? String(this.filter.brand);
      case 'minPrice':
        return `Min $${this.filter.minPrice}`;
      case 'maxPrice':
        return `Max $${this.filter.maxPrice}`;
      case 'rating':
        return `${this.filter.rating}+ Stars`;
      case 'availability':
        return this.filter.availability === 'in_stock' ? 'In Stock' : 'Out of Stock';
      case 'discount':
        return 'On Discount';
      case 'featured':
        return 'Featured';
      case 'trending':
        return 'Trending';
      case 'bestSeller':
        return 'Best Seller';
      default:
        return String(key);
    }
  }
}

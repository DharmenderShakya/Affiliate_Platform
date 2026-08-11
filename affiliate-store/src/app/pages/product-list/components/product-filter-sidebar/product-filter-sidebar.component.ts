import { ChangeDetectionStrategy, Component, EventEmitter, Input, Output } from '@angular/core';
import { StoreBrandSummary } from '../../../../shared/models/store-brand-summary.model';
import { StoreCategorySummary } from '../../../../shared/models/store-category-summary.model';
import { Availability, ProductFilter } from '../../models/product-filter.model';
import { PriceRange } from '../price-filter/price-filter.component';

@Component({
  selector: 'app-product-filter-sidebar',
  templateUrl: './product-filter-sidebar.component.html',
  styleUrl: './product-filter-sidebar.component.scss',
  standalone: false,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ProductFilterSidebarComponent {
  @Input() filter: ProductFilter = { page: 0, size: 24 };
  @Input() categories: StoreCategorySummary[] = [];
  @Input() brands: StoreBrandSummary[] = [];
  @Input() hideCategoryFilter = false;
  @Input() hideBrandFilter = false;
  @Input() open = false;

  @Output() filterChange = new EventEmitter<Partial<ProductFilter>>();
  @Output() clearAll = new EventEmitter<void>();
  @Output() closeDrawer = new EventEmitter<void>();

  get hasActiveFilters(): boolean {
    const { page, size, sort, search, ...rest } = this.filter;
    return Object.values(rest).some((value) => value !== undefined && value !== null);
  }

  onCategorySelected(slug: string | null): void {
    this.filterChange.emit({ category: slug ?? undefined });
  }

  onBrandSelected(slug: string | null): void {
    this.filterChange.emit({ brand: slug ?? undefined });
  }

  onPriceChange(range: PriceRange): void {
    this.filterChange.emit({ minPrice: range.minPrice, maxPrice: range.maxPrice });
  }

  onRatingSelected(rating: number | null): void {
    this.filterChange.emit({ rating: rating ?? undefined });
  }

  onAvailabilitySelected(availability: Availability | null): void {
    this.filterChange.emit({ availability: availability ?? undefined });
  }

  toggleQuickFilter(key: 'discount' | 'featured' | 'trending' | 'bestSeller'): void {
    const patch: Partial<ProductFilter> = { [key]: this.filter[key] ? undefined : true };
    this.filterChange.emit(patch);
  }

  onRemoveChip(key: keyof ProductFilter): void {
    const patch: Partial<ProductFilter> = { [key]: undefined };
    this.filterChange.emit(patch);
  }
}

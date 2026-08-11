import { ChangeDetectionStrategy, Component, EventEmitter, Input, Output } from '@angular/core';
import { StoreBrandSummary } from '../../../../shared/models/store-brand-summary.model';
import { StoreCategorySummary } from '../../../../shared/models/store-category-summary.model';
import { Availability, CategoryProductFilter } from '../../models/category-product-filter.model';
import { PriceRange } from '../price-filter/price-filter.component';

@Component({
  selector: 'app-category-filter-sidebar',
  templateUrl: './filter-sidebar.component.html',
  styleUrl: './filter-sidebar.component.scss',
  standalone: false,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class FilterSidebarComponent {
  @Input() filter: CategoryProductFilter = { page: 0, size: 12 };
  @Input() brands: StoreBrandSummary[] = [];
  @Input() subCategories: StoreCategorySummary[] = [];
  @Input() minPrice: number | null = null;
  @Input() maxPrice: number | null = null;
  @Input() open = false;

  @Output() filterChange = new EventEmitter<Partial<CategoryProductFilter>>();
  @Output() clearAll = new EventEmitter<void>();
  @Output() closeDrawer = new EventEmitter<void>();

  get boundMin(): number {
    return this.minPrice ?? 0;
  }

  get boundMax(): number {
    return this.maxPrice ?? 5000;
  }

  get hasActiveFilters(): boolean {
    const { page, size, search, sort, ...rest } = this.filter;
    return Object.values(rest).some((value) => value !== undefined && value !== null);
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
    this.filterChange.emit({ [key]: this.filter[key] ? undefined : true });
  }
}

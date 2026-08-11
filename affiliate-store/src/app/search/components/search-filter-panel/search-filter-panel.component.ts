import { ChangeDetectionStrategy, Component, EventEmitter, Input, Output } from '@angular/core';
import { StoreBrandSummary } from '../../../shared/models/store-brand-summary.model';
import { StoreCategorySummary } from '../../../shared/models/store-category-summary.model';
import { Availability } from '../../../pages/product-list/models/product-filter.model';
import { PriceRange } from '../../../pages/product-list/components/price-filter/price-filter.component';
import { SearchQueryParams } from '../../models/search-query-params.model';

/**
 * Product-specific facets (Category/Brand/Price/Rating/Availability/
 * Discount) for the search results page — shown when the content-type
 * filter is 'all' or 'products'. Composes the same filter atoms the
 * /products listing already uses (CategoryFilterComponent,
 * BrandFilterComponent, PriceFilterComponent, RatingFilterComponent,
 * AvailabilityFilterComponent, exported from ProductListModule) instead of
 * duplicating them.
 */
@Component({
  selector: 'app-search-filter-panel',
  templateUrl: './search-filter-panel.component.html',
  styleUrl: './search-filter-panel.component.scss',
  standalone: false,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class SearchFilterPanelComponent {
  @Input() params: SearchQueryParams = { q: '', type: 'all', sort: 'relevance', page: 0, size: 20 };
  @Input() categories: StoreCategorySummary[] = [];
  @Input() brands: StoreBrandSummary[] = [];
  @Input() open = false;

  @Output() filterChange = new EventEmitter<Partial<SearchQueryParams>>();
  @Output() clearAll = new EventEmitter<void>();
  @Output() closeDrawer = new EventEmitter<void>();

  get hasActiveFilters(): boolean {
    const { category, brand, minPrice, maxPrice, rating, availability, discount } = this.params;
    return [category, brand, minPrice, maxPrice, rating, availability, discount].some(
      (value) => value !== undefined && value !== null,
    );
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

  toggleDiscount(): void {
    this.filterChange.emit({ discount: this.params.discount ? undefined : true });
  }
}

import { ChangeDetectionStrategy, Component, EventEmitter, Input, Output } from '@angular/core';
import { Product } from '../../../../shared/models/product.model';
import { StoreBrandSummary } from '../../../../shared/models/store-brand-summary.model';
import { StoreCategorySummary } from '../../../../shared/models/store-category-summary.model';
import { BreadcrumbItem } from '../../../../shared/models/breadcrumb-item.model';
import { ProductFilter } from '../../models/product-filter.model';

/**
 * Shared toolbar + sidebar + grid + pagination layout reused by all four
 * listing pages (general/category/brand/search) — each page owns its own
 * data fetching and URL/query-param sync, and just feeds this component
 * the result.
 */
@Component({
  selector: 'app-product-catalog',
  templateUrl: './product-catalog.component.html',
  styleUrl: './product-catalog.component.scss',
  standalone: false,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ProductCatalogComponent {
  @Input() pageTitle = 'Products';
  @Input() breadcrumbItems: BreadcrumbItem[] = [];
  @Input() products: Product[] = [];
  @Input() loading = false;
  @Input() error = false;
  @Input() totalElements = 0;
  @Input() totalPages = 0;
  @Input() filter: ProductFilter = { page: 0, size: 24 };
  @Input() categories: StoreCategorySummary[] = [];
  @Input() brands: StoreBrandSummary[] = [];
  @Input() hideCategoryFilter = false;
  @Input() hideBrandFilter = false;
  @Input() showSearchBar = true;

  @Output() filterChange = new EventEmitter<Partial<ProductFilter>>();
  @Output() pageChange = new EventEmitter<number>();
  @Output() sizeChange = new EventEmitter<number>();
  @Output() sortChange = new EventEmitter<string>();
  @Output() searchSubmit = new EventEmitter<string>();
  @Output() retry = new EventEmitter<void>();

  mobileFiltersOpen = false;

  openMobileFilters(): void {
    this.mobileFiltersOpen = true;
  }

  closeMobileFilters(): void {
    this.mobileFiltersOpen = false;
  }

  onClearAll(): void {
    this.filterChange.emit({
      search: undefined,
      category: this.hideCategoryFilter ? this.filter.category : undefined,
      brand: this.hideBrandFilter ? this.filter.brand : undefined,
      minPrice: undefined,
      maxPrice: undefined,
      rating: undefined,
      availability: undefined,
      discount: undefined,
      featured: undefined,
      trending: undefined,
      bestSeller: undefined,
    });
  }
}

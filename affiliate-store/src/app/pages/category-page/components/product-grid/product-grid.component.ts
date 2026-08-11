import { Component, Input, OnChanges, SimpleChanges } from '@angular/core';
import { Product } from '../../../../shared/models/product.model';
import { CategoryFilters } from '../../models/category-filters.model';
import { CategoryProductFilter, createDefaultCategoryProductFilter } from '../../models/category-product-filter.model';
import { StoreCategoryDetailService } from '../../services/store-category-detail.service';

interface SortOption {
  value: string;
  label: string;
}

/**
 * The PRODUCT_GRID section - the one section_type that carries no embedded
 * data (see CategoryPageSectionView on the backend); it fetches and
 * paginates products independently, scoped to the category by slug, and
 * owns the filter sidebar that sits alongside it.
 */
@Component({
  selector: 'app-category-product-grid',
  templateUrl: './product-grid.component.html',
  styleUrl: './product-grid.component.scss',
  standalone: false,
})
export class ProductGridComponent implements OnChanges {
  @Input({ required: true }) slug!: string;
  @Input() filters: CategoryFilters | null = null;

  readonly sortOptions: SortOption[] = [
    { value: 'newest', label: 'Newest' },
    { value: 'popularity', label: 'Popularity' },
    { value: 'rating', label: 'Highest Rated' },
    { value: 'price-asc', label: 'Price: Low to High' },
    { value: 'price-desc', label: 'Price: High to Low' },
    { value: 'discount', label: 'Discount' },
    { value: 'best-selling', label: 'Best Selling' },
    { value: 'az', label: 'Name: A-Z' },
    { value: 'za', label: 'Name: Z-A' },
  ];

  filter: CategoryProductFilter = createDefaultCategoryProductFilter();
  products: Product[] = [];
  loading = true;
  totalPages = 0;
  totalElements = 0;
  sidebarOpen = false;

  constructor(private readonly categoryDetailService: StoreCategoryDetailService) {}

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['slug']) {
      this.filter = createDefaultCategoryProductFilter();
      this.load();
    }
  }

  onFilterChange(patch: Partial<CategoryProductFilter>): void {
    this.filter = { ...this.filter, ...patch, page: 0 };
    this.load();
  }

  onClearAll(): void {
    this.filter = createDefaultCategoryProductFilter();
    this.load();
  }

  onSortChange(sort: string): void {
    this.filter = { ...this.filter, sort, page: 0 };
    this.load();
  }

  onPageChange(page: number): void {
    this.filter = { ...this.filter, page };
    this.load();
  }

  toggleSidebar(open: boolean): void {
    this.sidebarOpen = open;
  }

  private load(): void {
    this.loading = true;
    this.categoryDetailService.getProducts(this.slug, this.filter).subscribe({
      next: (result) => {
        this.products = result.content;
        this.totalPages = result.totalPages;
        this.totalElements = result.totalElements;
        this.loading = false;
      },
      error: () => {
        this.products = [];
        this.loading = false;
      },
    });
  }
}

import { Component, Input, OnChanges, SimpleChanges } from '@angular/core';
import { Product } from '../../../../shared/models/product.model';
import { BrandDetailService } from '../../services/brand-detail.service';

const PAGE_SIZE = 12;

interface SortOption {
  value: string;
  label: string;
}

/** Search + sort + pagination for the brand page's full product grid — a lighter self-contained sibling of the product-list feature's catalog UI. */
@Component({
  selector: 'app-product-grid',
  templateUrl: './product-grid.component.html',
  styleUrl: './product-grid.component.scss',
  standalone: false,
})
export class ProductGridComponent implements OnChanges {
  @Input({ required: true }) slug!: string;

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

  products: Product[] = [];
  loading = true;
  searchTerm = '';
  sort = 'newest';
  page = 0;
  totalPages = 0;
  totalElements = 0;

  constructor(private readonly brandDetailService: BrandDetailService) {}

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['slug']) {
      this.page = 0;
      this.load();
    }
  }

  onSearchSubmit(): void {
    this.page = 0;
    this.load();
  }

  onSortChange(sort: string): void {
    this.sort = sort;
    this.page = 0;
    this.load();
  }

  onPageChange(page: number): void {
    this.page = page;
    this.load();
  }

  private load(): void {
    this.loading = true;
    this.brandDetailService
      .getProducts(this.slug, { search: this.searchTerm || undefined, sort: this.sort, page: this.page, size: PAGE_SIZE })
      .subscribe({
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

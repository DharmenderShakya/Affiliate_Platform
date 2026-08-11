import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { forkJoin } from 'rxjs';
import { Product } from '../../models/product.model';
import { ProductFilter, DEFAULT_PRODUCT_FILTER } from '../../models/product-filter.model';
import { ProductSort, DEFAULT_PRODUCT_SORT } from '../../models/product-sort.model';
import { ProductService } from '../../services/product.service';
import { Category } from '../../../category/models/category.model';
import { Brand } from '../../../brand/models/brand.model';
import { CategoryService } from '../../../category/services/category.service';
import { BrandService } from '../../../brand/services/brand.service';
import { ToastService } from '../../../../shared/services/toast.service';

@Component({
  selector: 'app-product-list',
  templateUrl: './product-list.component.html',
  styleUrls: ['./product-list.component.scss'],
  standalone: false,
})
export class ProductListComponent implements OnInit {
  products: Product[] = [];
  categories: Category[] = [];
  brands: Brand[] = [];
  loading = true;
  errorMessage: string | null = null;

  filter: ProductFilter = { ...DEFAULT_PRODUCT_FILTER };
  sort: ProductSort = { ...DEFAULT_PRODUCT_SORT };

  /** Zero-based to match Spring's Pageable. */
  page = 0;
  pageSize = 20;
  readonly pageSizeOptions = [10, 20, 50];
  totalElements = 0;
  totalPages = 0;

  deleteTarget: Product | null = null;
  deleteBusy = false;
  activeBusyId: string | null = null;
  publishBusyId: string | null = null;

  constructor(
    private readonly productService: ProductService,
    private readonly categoryService: CategoryService,
    private readonly brandService: BrandService,
    private readonly router: Router,
    private readonly toast: ToastService,
  ) {}

  ngOnInit(): void {
    forkJoin({
      categories: this.categoryService.getAll(),
      brands: this.brandService.getAll(),
    }).subscribe({
      next: ({ categories, brands }) => {
        this.categories = categories;
        this.brands = brands;
      },
      error: () => undefined,
    });

    this.load();
  }

  load(): void {
    this.loading = true;
    this.errorMessage = null;

    this.productService.search(this.filter, this.page, this.pageSize, this.sort).subscribe({
      next: (result) => {
        this.products = result.content;
        this.totalElements = result.totalElements;
        this.totalPages = result.totalPages;
        this.loading = false;
      },
      error: (error) => {
        this.loading = false;
        this.errorMessage = error?.error?.message ?? 'Unable to load products.';
      },
    });
  }

  /** Windowed around the current page (max 7) so large catalogs don't render hundreds of page buttons. */
  get pageNumbers(): number[] {
    const windowSize = 7;
    let start = Math.max(0, this.page - Math.floor(windowSize / 2));
    const end = Math.min(this.totalPages, start + windowSize);
    start = Math.max(0, end - windowSize);
    return Array.from({ length: end - start }, (_, index) => start + index);
  }

  onFilterChange(filter: ProductFilter): void {
    this.filter = filter;
    this.page = 0;
    this.load();
  }

  onSortChange(sort: ProductSort): void {
    this.sort = sort;
    this.load();
  }

  onPageChange(page: number): void {
    if (page >= 0 && page < this.totalPages) {
      this.page = page;
      this.load();
    }
  }

  onPageSizeChange(size: number): void {
    this.pageSize = size;
    this.page = 0;
    this.load();
  }

onAddNew(): void {
  this.router.navigate(['/products/add']).then(result => {
    console.log('Navigation:', result);
  });
}

  onView(product: Product): void {
    this.router.navigate(['/products', product.id]);
  }

  onEdit(product: Product): void {
    this.router.navigate(['/products', product.id, 'edit']);
  }

  onDeleteRequest(product: Product): void {
    this.deleteTarget = product;
  }

  onDeleteCancel(): void {
    this.deleteTarget = null;
  }

  onDeleteConfirm(): void {
    if (!this.deleteTarget) {
      return;
    }

    const target = this.deleteTarget;
    this.deleteBusy = true;

    this.productService.delete(target.id).subscribe({
      next: () => {
        this.deleteBusy = false;
        this.deleteTarget = null;
        this.toast.success(`Product "${target.name}" deleted successfully.`);
        this.load();
      },
      error: (error) => {
        this.deleteBusy = false;
        this.toast.error(error?.error?.message ?? 'Unable to delete product.');
      },
    });
  }

  onToggleActive(product: Product): void {
    this.activeBusyId = product.id;
    const request$ = product.active ? this.productService.deactivate(product.id) : this.productService.activate(product.id);

    request$.subscribe({
      next: (updated) => {
        this.activeBusyId = null;
        this.products = this.products.map((existing) => (existing.id === updated.id ? updated : existing));
        this.toast.success(`Product "${updated.name}" is now ${updated.active ? 'active' : 'inactive'}.`);
      },
      error: (error) => {
        this.activeBusyId = null;
        this.toast.error(error?.error?.message ?? 'Unable to update product status.');
      },
    });
  }

  onTogglePublished(product: Product): void {
    this.publishBusyId = product.id;
    const request$ = product.published
      ? this.productService.unpublish(product.id)
      : this.productService.publish(product.id);

    request$.subscribe({
      next: (updated) => {
        this.publishBusyId = null;
        this.products = this.products.map((existing) => (existing.id === updated.id ? updated : existing));
        this.toast.success(`Product "${updated.name}" is now ${updated.published ? 'published' : 'a draft'}.`);
      },
      error: (error) => {
        this.publishBusyId = null;
        this.toast.error(error?.error?.message ?? 'Unable to update product publish state.');
      },
    });
  }
}

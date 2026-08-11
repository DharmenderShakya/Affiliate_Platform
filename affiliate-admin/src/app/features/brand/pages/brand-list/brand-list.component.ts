import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { Brand } from '../../models/brand.model';
import { BrandRequest } from '../../models/brand-request.model';
import { BrandFilter, DEFAULT_BRAND_FILTER } from '../../models/brand-filter.model';
import { BrandSort, DEFAULT_BRAND_SORT } from '../../models/brand-sort.model';
import { BrandService } from '../../services/brand.service';
import { ToastService } from '../../../../shared/services/toast.service';

@Component({
  selector: 'app-brand-list',
  templateUrl: './brand-list.component.html',
  styleUrls: ['./brand-list.component.scss'],
  standalone: false,
})
export class BrandListComponent implements OnInit {
  allBrands: Brand[] = [];
  loading = true;
  errorMessage: string | null = null;

  filter: BrandFilter = { ...DEFAULT_BRAND_FILTER };
  sort: BrandSort = { ...DEFAULT_BRAND_SORT };
  page = 1;
  pageSize = 10;
  readonly pageSizeOptions = [10, 25, 50];

  deleteTarget: Brand | null = null;
  deleteBusy = false;
  toggleBusyId: string | null = null;

  constructor(
    private readonly brandService: BrandService,
    private readonly router: Router,
    private readonly toast: ToastService,
  ) {}

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.loading = true;
    this.errorMessage = null;
    this.brandService.getAll().subscribe({
      next: (brands) => {
        this.allBrands = brands;
        this.loading = false;
      },
      error: (error) => {
        this.loading = false;
        this.errorMessage = error?.error?.message ?? 'Unable to load brands.';
      },
    });
  }

  get filteredBrands(): Brand[] {
    const term = this.filter.search.trim().toLowerCase();

    const filtered = this.allBrands.filter((brand) => {
      const matchesSearch =
        !term || brand.name.toLowerCase().includes(term) || brand.slug.toLowerCase().includes(term);
      const matchesStatus = this.filter.status === 'all' || (this.filter.status === 'active') === brand.active;
      return matchesSearch && matchesStatus;
    });

    return filtered.sort((a, b) => this.compare(a, b));
  }

  get totalItems(): number {
    return this.filteredBrands.length;
  }

  get totalPages(): number {
    return Math.max(1, Math.ceil(this.totalItems / this.pageSize));
  }

  get pagedBrands(): Brand[] {
    const filtered = this.filteredBrands;
    const currentPage = Math.min(this.page, Math.max(1, Math.ceil(filtered.length / this.pageSize)));
    const start = (currentPage - 1) * this.pageSize;
    return filtered.slice(start, start + this.pageSize);
  }

  get pageNumbers(): number[] {
    return Array.from({ length: this.totalPages }, (_, index) => index + 1);
  }

  onFilterChange(filter: BrandFilter): void {
    this.filter = filter;
    this.page = 1;
  }

  onSortChange(sort: BrandSort): void {
    this.sort = sort;
  }

  onPageChange(page: number): void {
    if (page >= 1 && page <= this.totalPages) {
      this.page = page;
    }
  }

  onPageSizeChange(size: number): void {
    this.pageSize = size;
    this.page = 1;
  }

  onAddNew(): void {
    this.router.navigate(['/brands/add']);
  }

  onView(brand: Brand): void {
    this.router.navigate(['/brands', brand.id]);
  }

  onEdit(brand: Brand): void {
    this.router.navigate(['/brands', brand.id, 'edit']);
  }

  onDeleteRequest(brand: Brand): void {
    this.deleteTarget = brand;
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

    this.brandService.delete(target.id).subscribe({
      next: () => {
        this.deleteBusy = false;
        this.deleteTarget = null;
        this.allBrands = this.allBrands.filter((brand) => brand.id !== target.id);
        this.toast.success(`Brand "${target.name}" deleted successfully.`);
      },
      error: (error) => {
        this.deleteBusy = false;
        this.toast.error(error?.error?.message ?? 'Unable to delete brand.');
      },
    });
  }

  onToggleStatus(brand: Brand): void {
    this.toggleBusyId = brand.id;

    const request: BrandRequest = {
      name: brand.name,
      slug: brand.slug,
      description: brand.description ?? undefined,
      logoUrl: brand.logoUrl ?? undefined,
      bannerUrl: brand.bannerUrl ?? undefined,
      websiteUrl: brand.websiteUrl ?? undefined,
      displayOrder: brand.displayOrder,
      active: !brand.active,
    };

    this.brandService.update(brand.id, request).subscribe({
      next: (updated) => {
        this.toggleBusyId = null;
        this.allBrands = this.allBrands.map((existing) => (existing.id === updated.id ? updated : existing));
        this.toast.success(`Brand "${updated.name}" is now ${updated.active ? 'active' : 'inactive'}.`);
      },
      error: (error) => {
        this.toggleBusyId = null;
        this.toast.error(error?.error?.message ?? 'Unable to update brand status.');
      },
    });
  }

  private compare(a: Brand, b: Brand): number {
    const dir = this.sort.direction === 'asc' ? 1 : -1;
    const va = a[this.sort.field];
    const vb = b[this.sort.field];

    if (typeof va === 'number' && typeof vb === 'number') {
      return (va - vb) * dir;
    }

    return String(va ?? '').localeCompare(String(vb ?? '')) * dir;
  }
}

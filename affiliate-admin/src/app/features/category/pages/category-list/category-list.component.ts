import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { Category } from '../../models/category.model';
import { CategoryRequest } from '../../models/category-request.model';
import { CategoryFilter, DEFAULT_CATEGORY_FILTER } from '../../models/category-filter.model';
import { CategorySort, DEFAULT_CATEGORY_SORT } from '../../models/category-sort.model';
import { CategoryService } from '../../services/category.service';
import { ToastService } from '../../../../shared/services/toast.service';

@Component({
  selector: 'app-category-list',
  templateUrl: './category-list.component.html',
  styleUrls: ['./category-list.component.scss'],
  standalone: false,
})
export class CategoryListComponent implements OnInit {
  allCategories: Category[] = [];
  loading = true;
  errorMessage: string | null = null;

  filter: CategoryFilter = { ...DEFAULT_CATEGORY_FILTER };
  sort: CategorySort = { ...DEFAULT_CATEGORY_SORT };
  page = 1;
  pageSize = 10;
  readonly pageSizeOptions = [10, 25, 50];

  deleteTarget: Category | null = null;
  deleteBusy = false;
  toggleBusyId: string | null = null;

  constructor(
    private readonly categoryService: CategoryService,
    private readonly router: Router,
    private readonly toast: ToastService,
  ) {}

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.loading = true;
    this.errorMessage = null;
    this.categoryService.getAll().subscribe({
      next: (categories) => {
        this.allCategories = categories;
        this.loading = false;
      },
      error: (error) => {
        this.loading = false;
        this.errorMessage = error?.error?.message ?? 'Unable to load categories.';
      },
    });
  }

  get parentOptions(): Category[] {
    return [...this.allCategories].sort((a, b) => a.name.localeCompare(b.name));
  }

  get filteredCategories(): Category[] {
    const term = this.filter.search.trim().toLowerCase();

    const filtered = this.allCategories.filter((category) => {
      const matchesSearch =
        !term || category.name.toLowerCase().includes(term) || category.slug.toLowerCase().includes(term);
      const matchesStatus =
        this.filter.status === 'all' || (this.filter.status === 'active') === category.active;
      const matchesParent =
        this.filter.parentId === 'all' ||
        (this.filter.parentId === '' ? category.parentId === null : category.parentId === this.filter.parentId);
      return matchesSearch && matchesStatus && matchesParent;
    });

    return filtered.sort((a, b) => this.compare(a, b));
  }

  get totalItems(): number {
    return this.filteredCategories.length;
  }

  get totalPages(): number {
    return Math.max(1, Math.ceil(this.totalItems / this.pageSize));
  }

  get pagedCategories(): Category[] {
    const filtered = this.filteredCategories;
    const currentPage = Math.min(this.page, Math.max(1, Math.ceil(filtered.length / this.pageSize)));
    const start = (currentPage - 1) * this.pageSize;
    return filtered.slice(start, start + this.pageSize);
  }

  get pageNumbers(): number[] {
    return Array.from({ length: this.totalPages }, (_, index) => index + 1);
  }

  onFilterChange(filter: CategoryFilter): void {
    this.filter = filter;
    this.page = 1;
  }

  onSortChange(sort: CategorySort): void {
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
    this.router.navigate(['/categories/add']);
  }

  onView(category: Category): void {
    this.router.navigate(['/categories', category.id]);
  }

  onEdit(category: Category): void {
    this.router.navigate(['/categories', category.id, 'edit']);
  }

  onDeleteRequest(category: Category): void {
    this.deleteTarget = category;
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

    this.categoryService.delete(target.id).subscribe({
      next: () => {
        this.deleteBusy = false;
        this.deleteTarget = null;
        this.allCategories = this.allCategories.filter((category) => category.id !== target.id);
        this.toast.success(`Category "${target.name}" deleted successfully.`);
      },
      error: (error) => {
        this.deleteBusy = false;
        this.toast.error(error?.error?.message ?? 'Unable to delete category.');
      },
    });
  }

  onToggleStatus(category: Category): void {
    this.toggleBusyId = category.id;

    const request: CategoryRequest = {
      name: category.name,
      slug: category.slug,
      description: category.description ?? undefined,
      imageUrl: category.imageUrl ?? undefined,
      parentId: category.parentId,
      displayOrder: category.displayOrder,
      active: !category.active,
    };

    this.categoryService.update(category.id, request).subscribe({
      next: (updated) => {
        this.toggleBusyId = null;
        this.allCategories = this.allCategories.map((existing) =>
          existing.id === updated.id ? updated : existing,
        );
        this.toast.success(`Category "${updated.name}" is now ${updated.active ? 'active' : 'inactive'}.`);
      },
      error: (error) => {
        this.toggleBusyId = null;
        this.toast.error(error?.error?.message ?? 'Unable to update category status.');
      },
    });
  }

  private compare(a: Category, b: Category): number {
    const dir = this.sort.direction === 'asc' ? 1 : -1;
    const va = a[this.sort.field];
    const vb = b[this.sort.field];

    if (typeof va === 'number' && typeof vb === 'number') {
      return (va - vb) * dir;
    }

    return String(va ?? '').localeCompare(String(vb ?? '')) * dir;
  }
}

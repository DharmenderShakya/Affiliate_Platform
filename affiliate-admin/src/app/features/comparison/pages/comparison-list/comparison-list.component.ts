import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { forkJoin } from 'rxjs';
import { Comparison } from '../../models/comparison.model';
import { ComparisonRequest } from '../../models/comparison-request.model';
import { ComparisonFilter, DEFAULT_COMPARISON_FILTER } from '../../models/comparison-filter.model';
import { ComparisonSort, DEFAULT_COMPARISON_SORT } from '../../models/comparison-sort.model';
import { ComparisonService } from '../../services/comparison.service';
import { BlogTagSummary } from '../../../blog/models/blog-tag-summary.model';
import { BlogArticleService } from '../../../blog/services/blog-article.service';
import { Category } from '../../../category/models/category.model';
import { CategoryService } from '../../../category/services/category.service';
import { ToastService } from '../../../../shared/services/toast.service';

@Component({
  selector: 'app-comparison-list',
  templateUrl: './comparison-list.component.html',
  styleUrls: ['./comparison-list.component.scss'],
  standalone: false,
})
export class ComparisonListComponent implements OnInit {
  comparisons: Comparison[] = [];
  categories: Category[] = [];
  tags: BlogTagSummary[] = [];
  loading = true;
  errorMessage: string | null = null;

  filter: ComparisonFilter = { ...DEFAULT_COMPARISON_FILTER };
  sort: ComparisonSort = { ...DEFAULT_COMPARISON_SORT };

  /** Zero-based to match Spring's Pageable. */
  page = 0;
  pageSize = 20;
  readonly pageSizeOptions = [10, 20, 50];
  totalElements = 0;
  totalPages = 0;

  deleteTarget: Comparison | null = null;
  deleteBusy = false;

  constructor(
    private readonly comparisonService: ComparisonService,
    private readonly categoryService: CategoryService,
    private readonly blogArticleService: BlogArticleService,
    private readonly router: Router,
    private readonly toast: ToastService,
  ) {}

  ngOnInit(): void {
    forkJoin({
      categories: this.categoryService.getAll(),
      tags: this.blogArticleService.getTags(),
    }).subscribe({
      next: ({ categories, tags }) => {
        this.categories = categories;
        this.tags = tags;
      },
      error: () => undefined,
    });

    this.load();
  }

  load(): void {
    this.loading = true;
    this.errorMessage = null;

    this.comparisonService.search(this.filter, this.page, this.pageSize, this.sort).subscribe({
      next: (result) => {
        this.comparisons = result.content;
        this.totalElements = result.totalElements;
        this.totalPages = result.totalPages;
        this.loading = false;
      },
      error: (error) => {
        this.loading = false;
        this.errorMessage = error?.error?.message ?? 'Unable to load comparisons.';
      },
    });
  }

  /** Windowed around the current page (max 7) so large libraries don't render hundreds of page buttons. */
  get pageNumbers(): number[] {
    const windowSize = 7;
    let start = Math.max(0, this.page - Math.floor(windowSize / 2));
    const end = Math.min(this.totalPages, start + windowSize);
    start = Math.max(0, end - windowSize);
    return Array.from({ length: end - start }, (_, index) => start + index);
  }

  onFilterChange(filter: ComparisonFilter): void {
    this.filter = filter;
    this.page = 0;
    this.load();
  }

  onSortChange(sort: ComparisonSort): void {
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
    this.router.navigate(['/comparisons/add']);
  }

  onView(comparison: Comparison): void {
    this.router.navigate(['/comparisons', comparison.id]);
  }

  onEdit(comparison: Comparison): void {
    this.router.navigate(['/comparisons', comparison.id, 'edit']);
  }

  /** No dedicated feature/unfeature endpoint exists - flips the flag via a normal update using the comparison's own content. */
  onFeatureToggle(comparison: Comparison): void {
    const nextFeatured = !comparison.featured;
    const request: ComparisonRequest = {
      title: comparison.title,
      slug: comparison.slug,
      excerpt: comparison.excerpt ?? undefined,
      content: comparison.content,
      featuredImageUrl: comparison.featuredImageUrl ?? undefined,
      categoryId: comparison.categoryId,
      tagIds: comparison.tags.map((tag) => tag.id),
      featured: nextFeatured,
    };

    this.comparisonService.update(comparison.id, request).subscribe({
      next: (updated) => {
        this.toast.success(nextFeatured ? `"${updated.title}" marked as featured.` : `"${updated.title}" removed from featured.`);
        this.load();
      },
      error: (error) => {
        this.toast.error(error?.error?.message ?? 'Unable to update featured status.');
      },
    });
  }

  onDeleteRequest(comparison: Comparison): void {
    this.deleteTarget = comparison;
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

    this.comparisonService.delete(target.id).subscribe({
      next: () => {
        this.deleteBusy = false;
        this.deleteTarget = null;
        this.toast.success(`Comparison "${target.title}" deleted successfully.`);
        this.load();
      },
      error: (error) => {
        this.deleteBusy = false;
        this.toast.error(error?.error?.message ?? 'Unable to delete comparison.');
      },
    });
  }
}

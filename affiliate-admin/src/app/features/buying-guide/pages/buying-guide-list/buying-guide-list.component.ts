import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { forkJoin } from 'rxjs';
import { BuyingGuide } from '../../models/buying-guide.model';
import { BuyingGuideRequest } from '../../models/buying-guide-request.model';
import { BuyingGuideFilter, DEFAULT_BUYING_GUIDE_FILTER } from '../../models/buying-guide-filter.model';
import { BuyingGuideSort, DEFAULT_BUYING_GUIDE_SORT } from '../../models/buying-guide-sort.model';
import { BuyingGuideService } from '../../services/buying-guide.service';
import { BlogTagSummary } from '../../../blog/models/blog-tag-summary.model';
import { BlogArticleService } from '../../../blog/services/blog-article.service';
import { Category } from '../../../category/models/category.model';
import { CategoryService } from '../../../category/services/category.service';
import { ToastService } from '../../../../shared/services/toast.service';

@Component({
  selector: 'app-buying-guide-list',
  templateUrl: './buying-guide-list.component.html',
  styleUrls: ['./buying-guide-list.component.scss'],
  standalone: false,
})
export class BuyingGuideListComponent implements OnInit {
  guides: BuyingGuide[] = [];
  categories: Category[] = [];
  tags: BlogTagSummary[] = [];
  loading = true;
  errorMessage: string | null = null;

  filter: BuyingGuideFilter = { ...DEFAULT_BUYING_GUIDE_FILTER };
  sort: BuyingGuideSort = { ...DEFAULT_BUYING_GUIDE_SORT };

  /** Zero-based to match Spring's Pageable. */
  page = 0;
  pageSize = 20;
  readonly pageSizeOptions = [10, 20, 50];
  totalElements = 0;
  totalPages = 0;

  deleteTarget: BuyingGuide | null = null;
  deleteBusy = false;

  constructor(
    private readonly buyingGuideService: BuyingGuideService,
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

    this.buyingGuideService.search(this.filter, this.page, this.pageSize, this.sort).subscribe({
      next: (result) => {
        this.guides = result.content;
        this.totalElements = result.totalElements;
        this.totalPages = result.totalPages;
        this.loading = false;
      },
      error: (error) => {
        this.loading = false;
        this.errorMessage = error?.error?.message ?? 'Unable to load buying guides.';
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

  onFilterChange(filter: BuyingGuideFilter): void {
    this.filter = filter;
    this.page = 0;
    this.load();
  }

  onSortChange(sort: BuyingGuideSort): void {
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
    this.router.navigate(['/buying-guides/add']);
  }

  onView(guide: BuyingGuide): void {
    this.router.navigate(['/buying-guides', guide.id]);
  }

  onEdit(guide: BuyingGuide): void {
    this.router.navigate(['/buying-guides', guide.id, 'edit']);
  }

  /** No dedicated feature/unfeature endpoint exists - flips the flag via a normal update using the guide's own content. */
  onFeatureToggle(guide: BuyingGuide): void {
    const nextFeatured = !guide.featured;
    const request: BuyingGuideRequest = {
      title: guide.title,
      slug: guide.slug,
      excerpt: guide.excerpt ?? undefined,
      content: guide.content,
      featuredImageUrl: guide.featuredImageUrl ?? undefined,
      categoryId: guide.categoryId,
      tagIds: guide.tags.map((tag) => tag.id),
      featured: nextFeatured,
    };

    this.buyingGuideService.update(guide.id, request).subscribe({
      next: (updated) => {
        this.toast.success(nextFeatured ? `"${updated.title}" marked as featured.` : `"${updated.title}" removed from featured.`);
        this.load();
      },
      error: (error) => {
        this.toast.error(error?.error?.message ?? 'Unable to update featured status.');
      },
    });
  }

  onDeleteRequest(guide: BuyingGuide): void {
    this.deleteTarget = guide;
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

    this.buyingGuideService.delete(target.id).subscribe({
      next: () => {
        this.deleteBusy = false;
        this.deleteTarget = null;
        this.toast.success(`Buying guide "${target.title}" deleted successfully.`);
        this.load();
      },
      error: (error) => {
        this.deleteBusy = false;
        this.toast.error(error?.error?.message ?? 'Unable to delete buying guide.');
      },
    });
  }
}

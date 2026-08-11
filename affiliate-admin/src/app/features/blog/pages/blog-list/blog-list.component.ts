import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { forkJoin } from 'rxjs';
import { BlogArticle } from '../../models/blog-article.model';
import { BlogFilter, DEFAULT_BLOG_FILTER } from '../../models/blog-filter.model';
import { BlogSort, DEFAULT_BLOG_SORT } from '../../models/blog-sort.model';
import { BlogTagSummary } from '../../models/blog-tag-summary.model';
import { BlogArticleService } from '../../services/blog-article.service';
import { Category } from '../../../category/models/category.model';
import { CategoryService } from '../../../category/services/category.service';
import { ToastService } from '../../../../shared/services/toast.service';

@Component({
  selector: 'app-blog-list',
  templateUrl: './blog-list.component.html',
  styleUrls: ['./blog-list.component.scss'],
  standalone: false,
})
export class BlogListComponent implements OnInit {
  articles: BlogArticle[] = [];
  categories: Category[] = [];
  tags: BlogTagSummary[] = [];
  loading = true;
  errorMessage: string | null = null;

  filter: BlogFilter = { ...DEFAULT_BLOG_FILTER };
  sort: BlogSort = { ...DEFAULT_BLOG_SORT };

  /** Zero-based to match Spring's Pageable. */
  page = 0;
  pageSize = 20;
  readonly pageSizeOptions = [10, 20, 50];
  totalElements = 0;
  totalPages = 0;

  deleteTarget: BlogArticle | null = null;
  deleteBusy = false;

  constructor(
    private readonly blogArticleService: BlogArticleService,
    private readonly categoryService: CategoryService,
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

    this.blogArticleService.search(this.filter, this.page, this.pageSize, this.sort).subscribe({
      next: (result) => {
        this.articles = result.content;
        this.totalElements = result.totalElements;
        this.totalPages = result.totalPages;
        this.loading = false;
      },
      error: (error) => {
        this.loading = false;
        this.errorMessage = error?.error?.message ?? 'Unable to load articles.';
      },
    });
  }

  /** Windowed around the current page (max 7) so large blogs don't render hundreds of page buttons. */
  get pageNumbers(): number[] {
    const windowSize = 7;
    let start = Math.max(0, this.page - Math.floor(windowSize / 2));
    const end = Math.min(this.totalPages, start + windowSize);
    start = Math.max(0, end - windowSize);
    return Array.from({ length: end - start }, (_, index) => start + index);
  }

  onFilterChange(filter: BlogFilter): void {
    this.filter = filter;
    this.page = 0;
    this.load();
  }

  onSortChange(sort: BlogSort): void {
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
    this.router.navigate(['/blog/add']);
  }

  onView(article: BlogArticle): void {
    this.router.navigate(['/blog', article.id]);
  }

  onEdit(article: BlogArticle): void {
    this.router.navigate(['/blog', article.id, 'edit']);
  }

  onDeleteRequest(article: BlogArticle): void {
    this.deleteTarget = article;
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

    this.blogArticleService.delete(target.id).subscribe({
      next: () => {
        this.deleteBusy = false;
        this.deleteTarget = null;
        this.toast.success(`Article "${target.title}" deleted successfully.`);
        this.load();
      },
      error: (error) => {
        this.deleteBusy = false;
        this.toast.error(error?.error?.message ?? 'Unable to delete article.');
      },
    });
  }
}

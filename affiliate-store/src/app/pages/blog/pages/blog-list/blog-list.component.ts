import { Component, OnDestroy, OnInit } from '@angular/core';
import { ActivatedRoute, Params, Router } from '@angular/router';
import { Subject } from 'rxjs';
import { takeUntil } from 'rxjs/operators';
import { environment } from '../../../../../environments/environment';
import { SeoService } from '../../../../core/services/seo.service';
import { STRUCTURED_DATA_IDS, StructuredDataService } from '../../../../core/services/structured-data.service';
import {
  BLOG_PAGE_SIZE,
  BlogSearchFilter,
  createDefaultBlogFilter,
} from '../../models/blog-search-filter.model';
import { BlogCategorySummary } from '../../models/blog-category-summary.model';
import { BlogTagSummary } from '../../models/blog-tag-summary.model';
import { StoreBlogSummary } from '../../models/store-blog-summary.model';
import { BlogService } from '../../services/blog.service';

interface SortOption {
  value: string;
  label: string;
}

const FEATURED_LIMIT = 4;
const POPULAR_LIMIT = 5;

@Component({
  selector: 'app-blog-list',
  templateUrl: './blog-list.component.html',
  styleUrl: './blog-list.component.scss',
  standalone: false,
})
export class BlogListComponent implements OnInit, OnDestroy {
  readonly sortOptions: SortOption[] = [
    { value: 'latest', label: 'Latest' },
    { value: 'oldest', label: 'Oldest' },
    { value: 'popular', label: 'Popular' },
    { value: 'mostViewed', label: 'Most Viewed' },
    { value: 'az', label: 'Name: A-Z' },
    { value: 'za', label: 'Name: Z-A' },
  ];

  filter: BlogSearchFilter = createDefaultBlogFilter();
  searchTerm = '';
  blogs: StoreBlogSummary[] = [];
  featuredBlogs: StoreBlogSummary[] = [];
  popularBlogs: StoreBlogSummary[] = [];
  categories: BlogCategorySummary[] = [];
  tags: BlogTagSummary[] = [];
  totalPages = 0;
  totalElements = 0;
  loading = true;
  error = false;

  private readonly destroy$ = new Subject<void>();

  constructor(
    private readonly route: ActivatedRoute,
    private readonly router: Router,
    private readonly blogService: BlogService,
    private readonly seo: SeoService,
    private readonly structuredData: StructuredDataService,
  ) {}

  ngOnInit(): void {
    this.blogService.getCategories().pipe(takeUntil(this.destroy$)).subscribe({
      next: (categories) => (this.categories = categories),
      error: () => (this.categories = []),
    });

    this.blogService.getTags().pipe(takeUntil(this.destroy$)).subscribe({
      next: (tags) => (this.tags = tags),
      error: () => (this.tags = []),
    });

    this.loadFeatured();
    this.loadPopular();

    this.route.queryParams.pipe(takeUntil(this.destroy$)).subscribe((params) => {
      this.filter = this.parseFilter(params);
      this.searchTerm = this.filter.search ?? '';
      this.load();
    });
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  get hasActiveFilters(): boolean {
    return !!(this.filter.search || this.filter.category || this.filter.tag || this.filter.sort);
  }

  onSearchSubmit(): void {
    this.navigateWithFilter({ search: this.searchTerm || undefined, page: 0 });
  }

  onCategoryChange(categorySlug: string): void {
    this.navigateWithFilter({ category: categorySlug || undefined, page: 0 });
  }

  onTagChange(tagSlug: string): void {
    this.navigateWithFilter({ tag: tagSlug || undefined, page: 0 });
  }

  onSortChange(sort: string): void {
    this.navigateWithFilter({ sort: sort || undefined, page: 0 });
  }

  onPageChange(page: number): void {
    this.navigateWithFilter({ page });
  }

  clearFilters(): void {
    this.searchTerm = '';
    this.router.navigate([], { relativeTo: this.route, queryParams: {} });
  }

  retry(): void {
    this.load();
  }

  private navigateWithFilter(patch: Partial<BlogSearchFilter>): void {
    const merged: BlogSearchFilter = { ...this.filter, ...patch };
    this.router.navigate([], { relativeTo: this.route, queryParams: this.toQueryParams(merged) });
  }

  private load(): void {
    this.loading = true;
    this.error = false;

    this.blogService.list(this.filter)
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: (result) => {
          this.blogs = result.content;
          this.totalPages = result.totalPages;
          this.totalElements = result.totalElements;
          this.loading = false;
          this.updateSeo();
        },
        error: () => {
          this.blogs = [];
          this.loading = false;
          this.error = true;
        },
      });
  }

  // Two extra calls, made once on init (not refetched on every filter/page
  // change) - featured/popular have no equivalent in the main sort options.
  private loadFeatured(): void {
    this.blogService.list({ sort: 'latest', page: 0, size: 20 })
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: (result) => (this.featuredBlogs = result.content.filter((blog) => blog.featured).slice(0, FEATURED_LIMIT)),
        error: () => (this.featuredBlogs = []),
      });
  }

  private loadPopular(): void {
    this.blogService.list({ sort: 'popular', page: 0, size: POPULAR_LIMIT })
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: (result) => (this.popularBlogs = result.content),
        error: () => (this.popularBlogs = []),
      });
  }

  private updateSeo(): void {
    const title = `Blog — ${environment.siteName}`;
    const description = 'Guides, tips and articles to help you shop smarter.';
    const canonicalUrl = `${environment.siteUrl}/blog`;

    this.seo.updatePageSeo({ title, description, canonicalUrl, type: 'website' });
    this.setBreadcrumbSchema();
    this.setItemListSchema();
  }

  private setBreadcrumbSchema(): void {
    this.seo.setStructuredData(
      STRUCTURED_DATA_IDS.breadcrumb,
      this.structuredData.buildBreadcrumbList([{ label: 'Home', url: '/' }, { label: 'Blog', url: '/blog' }]),
    );
  }

  private setItemListSchema(): void {
    if (this.blogs.length === 0) {
      this.seo.removeStructuredData(STRUCTURED_DATA_IDS.itemList);
      return;
    }
    this.seo.setStructuredData(
      STRUCTURED_DATA_IDS.itemList,
      this.structuredData.buildContentItemList(this.blogs, '/blog', this.filter.page * this.filter.size),
    );
  }

  private toQueryParams(filter: BlogSearchFilter): Params {
    const params: Params = {};
    if (filter.search) params['search'] = filter.search;
    if (filter.category) params['category'] = filter.category;
    if (filter.tag) params['tag'] = filter.tag;
    if (filter.sort) params['sort'] = filter.sort;
    if (filter.page > 0) params['page'] = filter.page;
    if (filter.size !== BLOG_PAGE_SIZE) params['size'] = filter.size;
    return params;
  }

  private parseFilter(params: Params): BlogSearchFilter {
    return {
      search: params['search'] || undefined,
      category: params['category'] || undefined,
      tag: params['tag'] || undefined,
      sort: params['sort'] || undefined,
      page: params['page'] ? Number(params['page']) : 0,
      size: params['size'] ? Number(params['size']) : BLOG_PAGE_SIZE,
    };
  }
}

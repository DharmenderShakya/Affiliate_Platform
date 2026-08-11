import { Component, OnDestroy, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { combineLatest, Subject } from 'rxjs';
import { map, takeUntil } from 'rxjs/operators';
import { environment } from '../../../../../environments/environment';
import { SeoService } from '../../../../core/services/seo.service';
import { STRUCTURED_DATA_IDS, StructuredDataService } from '../../../../core/services/structured-data.service';
import { BreadcrumbItem } from '../../../../shared/models/breadcrumb-item.model';
import { BLOG_PAGE_SIZE } from '../../models/blog-search-filter.model';
import { StoreBlogCategory } from '../../models/store-blog-category.model';
import { BlogService } from '../../services/blog.service';

@Component({
  selector: 'app-blog-category',
  templateUrl: './blog-category.component.html',
  styleUrl: './blog-category.component.scss',
  standalone: false,
})
export class BlogCategoryComponent implements OnInit, OnDestroy {
  category: StoreBlogCategory | null = null;
  loading = true;
  error = false;
  slug = '';
  page = 0;

  private readonly destroy$ = new Subject<void>();

  constructor(
    private readonly route: ActivatedRoute,
    private readonly router: Router,
    private readonly blogService: BlogService,
    private readonly seo: SeoService,
    private readonly structuredData: StructuredDataService,
  ) {}

  ngOnInit(): void {
    combineLatest([this.route.paramMap, this.route.queryParams])
      .pipe(
        map(([paramMap, queryParams]) => ({
          slug: paramMap.get('slug'),
          page: queryParams['page'] ? Number(queryParams['page']) : 0,
        })),
        takeUntil(this.destroy$),
      )
      .subscribe(({ slug, page }) => {
        if (!slug) {
          this.router.navigateByUrl('/not-found', { replaceUrl: true });
          return;
        }
        this.slug = slug;
        this.page = page;
        this.load();
      });
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  get breadcrumbItems(): BreadcrumbItem[] {
    if (!this.category) {
      return [];
    }
    return [{ label: 'Blog', url: '/blog' }, { label: this.category.name }];
  }

  onPageChange(page: number): void {
    this.router.navigate([], { relativeTo: this.route, queryParams: page > 0 ? { page } : {} });
  }

  retry(): void {
    this.load();
  }

  private load(): void {
    this.loading = true;
    this.error = false;

    this.blogService.getByCategory(this.slug, this.page, BLOG_PAGE_SIZE)
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: (category) => {
          this.category = category;
          this.loading = false;
          this.updateSeo(category);
        },
        error: (err: { status?: number }) => {
          this.loading = false;
          if (err.status === 404) {
            this.router.navigateByUrl('/not-found', { replaceUrl: true });
            return;
          }
          this.error = true;
        },
      });
  }

  private updateSeo(category: StoreBlogCategory): void {
    const title = `${category.name} Blog Articles — ${environment.siteName}`;
    const description = category.description ?? `Browse blog articles in ${category.name}.`;
    const canonicalUrl = `${environment.siteUrl}/blog/category/${category.slug}`;

    this.seo.updatePageSeo({
      title,
      description,
      canonicalUrl,
      type: 'website',
      image: category.imageUrl,
    });

    this.seo.setStructuredData(
      STRUCTURED_DATA_IDS.breadcrumb,
      this.structuredData.buildBreadcrumbList([
        { label: 'Home', url: '/' },
        { label: 'Blog', url: '/blog' },
        { label: category.name, url: `/blog/category/${category.slug}` },
      ]),
    );
  }
}

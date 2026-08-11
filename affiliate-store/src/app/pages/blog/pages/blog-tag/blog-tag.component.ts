import { Component, OnDestroy, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { combineLatest, Subject } from 'rxjs';
import { map, takeUntil } from 'rxjs/operators';
import { environment } from '../../../../../environments/environment';
import { SeoService } from '../../../../core/services/seo.service';
import { STRUCTURED_DATA_IDS, StructuredDataService } from '../../../../core/services/structured-data.service';
import { BreadcrumbItem } from '../../../../shared/models/breadcrumb-item.model';
import { BLOG_PAGE_SIZE } from '../../models/blog-search-filter.model';
import { StoreBlogTag } from '../../models/store-blog-tag.model';
import { BlogService } from '../../services/blog.service';

@Component({
  selector: 'app-blog-tag',
  templateUrl: './blog-tag.component.html',
  styleUrl: './blog-tag.component.scss',
  standalone: false,
})
export class BlogTagComponent implements OnInit, OnDestroy {
  tag: StoreBlogTag | null = null;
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
    if (!this.tag) {
      return [];
    }
    return [{ label: 'Blog', url: '/blog' }, { label: `#${this.tag.name}` }];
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

    this.blogService.getByTag(this.slug, this.page, BLOG_PAGE_SIZE)
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: (tag) => {
          this.tag = tag;
          this.loading = false;
          this.updateSeo(tag);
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

  private updateSeo(tag: StoreBlogTag): void {
    const title = `#${tag.name} Blog Articles — ${environment.siteName}`;
    const description = tag.description ?? `Browse blog articles tagged ${tag.name}.`;
    const canonicalUrl = `${environment.siteUrl}/blog/tag/${tag.slug}`;

    this.seo.updatePageSeo({ title, description, canonicalUrl, type: 'website' });

    this.seo.setStructuredData(
      STRUCTURED_DATA_IDS.breadcrumb,
      this.structuredData.buildBreadcrumbList([
        { label: 'Home', url: '/' },
        { label: 'Blog', url: '/blog' },
        { label: `#${tag.name}`, url: `/blog/tag/${tag.slug}` },
      ]),
    );
  }
}

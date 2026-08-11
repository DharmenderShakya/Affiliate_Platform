import { Component, OnDestroy, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { forkJoin, Subject } from 'rxjs';
import { takeUntil } from 'rxjs/operators';
import { environment } from '../../../../../environments/environment';
import { SeoService } from '../../../../core/services/seo.service';
import { STRUCTURED_DATA_IDS, StructuredDataService } from '../../../../core/services/structured-data.service';
import { BreadcrumbItem } from '../../../../shared/models/breadcrumb-item.model';
import { CategoryFilters } from '../../models/category-filters.model';
import { CategoryPage } from '../../models/category-page.model';
import { CategoryPageSectionView } from '../../models/category-page-section.model';
import { CategoryPageService } from '../../services/category-page.service';
import { StoreCategoryDetailService } from '../../services/store-category-detail.service';

@Component({
  selector: 'app-category-detail',
  templateUrl: './category-detail.component.html',
  styleUrl: './category-detail.component.scss',
  standalone: false,
})
export class CategoryDetailComponent implements OnInit, OnDestroy {
  page: CategoryPage | null = null;
  filters: CategoryFilters | null = null;
  loading = true;
  error = false;
  slug = '';

  private readonly destroy$ = new Subject<void>();

  constructor(
    private readonly route: ActivatedRoute,
    private readonly router: Router,
    private readonly categoryPageService: CategoryPageService,
    private readonly categoryDetailService: StoreCategoryDetailService,
    private readonly seo: SeoService,
    private readonly structuredData: StructuredDataService,
  ) {}

  ngOnInit(): void {
    this.route.paramMap.pipe(takeUntil(this.destroy$)).subscribe((params) => {
      const slug = params.get('slug');
      if (!slug) {
        this.router.navigateByUrl('/not-found', { replaceUrl: true });
        return;
      }
      this.slug = slug;
      this.load(slug);
    });
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  /** displayOrder-sorted so admin reordering in the page builder is honored regardless of API response order. */
  get orderedSections(): CategoryPageSectionView[] {
    return this.page ? [...this.page.sections].sort((a, b) => a.displayOrder - b.displayOrder) : [];
  }

  get breadcrumbItems(): BreadcrumbItem[] {
    return this.page ? [{ label: 'Products', url: '/products' }, { label: this.page.categoryName }] : [];
  }

  retry(): void {
    this.load(this.slug);
  }

  private load(slug: string): void {
    this.loading = true;
    this.error = false;

    forkJoin({
      page: this.categoryPageService.getPage(slug),
      filters: this.categoryDetailService.getFilters(slug),
    })
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: ({ page, filters }) => {
          this.page = page;
          this.filters = filters;
          this.loading = false;
          this.updateSeo(page);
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

  private updateSeo(page: CategoryPage): void {
    const seoContent = page.sections.find((section) => section.sectionType === 'SEO_CONTENT');
    const title = `${seoContent?.title ?? page.categoryName} — ${environment.siteName}`;
    const description =
      page.categoryDescription ?? `Shop ${page.categoryName} — hand-picked products, filterable by brand, price and rating.`;
    const canonicalUrl = `${environment.siteUrl}/category/${page.categorySlug}`;

    this.seo.updatePageSeo({
      title,
      description,
      canonicalUrl,
      type: 'website',
      image: page.categoryImageUrl,
    });
    this.setCategorySchema(page, canonicalUrl);
    this.setBreadcrumbSchema(page);
    this.setFaqSchema(page);
  }

  private setCategorySchema(page: CategoryPage, canonicalUrl: string): void {
    this.seo.setStructuredData(
      STRUCTURED_DATA_IDS.category,
      this.structuredData.buildWebPage({
        type: 'CollectionPage',
        name: page.categoryName,
        description: page.categoryDescription,
        url: canonicalUrl,
      }),
    );
  }

  private setBreadcrumbSchema(page: CategoryPage): void {
    const items = [{ label: 'Home', url: '/' }, { label: 'Products', url: '/products' }, { label: page.categoryName }];
    this.seo.setStructuredData(STRUCTURED_DATA_IDS.breadcrumb, this.structuredData.buildBreadcrumbList(items));
  }

  private setFaqSchema(page: CategoryPage): void {
    const faqSection = page.sections.find((section) => section.sectionType === 'FAQ' && section.faqs.length > 0);
    if (!faqSection) {
      this.seo.removeStructuredData(STRUCTURED_DATA_IDS.faq);
      return;
    }
    this.seo.setStructuredData(STRUCTURED_DATA_IDS.faq, this.structuredData.buildFaqPage(faqSection.faqs));
  }
}

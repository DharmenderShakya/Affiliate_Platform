import { Component, OnDestroy, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { forkJoin, Subject } from 'rxjs';
import { takeUntil } from 'rxjs/operators';
import { environment } from '../../../../../environments/environment';
import { SeoService } from '../../../../core/services/seo.service';
import { STRUCTURED_DATA_IDS, StructuredDataService } from '../../../../core/services/structured-data.service';
import { BreadcrumbItem } from '../../../../shared/models/breadcrumb-item.model';
import { FaqItem } from '../../../../shared/models/faq-item.model';
import { StoreContentSummary } from '../../../../shared/models/store-content-summary.model';
import { Brand } from '../../models/brand.model';
import { StoreBrandDetail } from '../../models/store-brand-detail.model';
import { BrandDetailService } from '../../services/brand-detail.service';

@Component({
  selector: 'app-brand-detail',
  templateUrl: './brand-detail.component.html',
  styleUrl: './brand-detail.component.scss',
  standalone: false,
})
export class BrandDetailComponent implements OnInit, OnDestroy {
  detail: StoreBrandDetail | null = null;
  faqs: FaqItem[] = [];
  buyingGuides: StoreContentSummary[] = [];
  comparisons: StoreContentSummary[] = [];
  blogs: StoreContentSummary[] = [];

  loading = true;
  error = false;
  slug = '';

  private readonly destroy$ = new Subject<void>();

  constructor(
    private readonly route: ActivatedRoute,
    private readonly router: Router,
    private readonly brandDetailService: BrandDetailService,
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

  get brand(): Brand | null {
    return this.detail?.brand ?? null;
  }

  get breadcrumbItems(): BreadcrumbItem[] {
    if (!this.brand) {
      return [];
    }
    return [{ label: 'Brands', url: '/brands' }, { label: this.brand.name }];
  }

  retry(): void {
    this.load(this.slug);
  }

  private load(slug: string): void {
    this.loading = true;
    this.error = false;

    forkJoin({
      detail: this.brandDetailService.getDetail(slug),
      faqs: this.brandDetailService.getFaqs(slug),
      buyingGuides: this.brandDetailService.getBuyingGuides(slug),
      comparisons: this.brandDetailService.getComparisons(slug),
      blogs: this.brandDetailService.getBlogs(slug),
    })
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: ({ detail, faqs, buyingGuides, comparisons, blogs }) => {
          this.detail = detail;
          this.faqs = faqs;
          this.buyingGuides = buyingGuides;
          this.comparisons = comparisons;
          this.blogs = blogs;
          this.loading = false;
          this.updateSeo(detail.brand);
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

  private updateSeo(brand: Brand): void {
    const title = `${brand.name} — ${environment.siteName}`;
    const description = brand.description ?? `Shop ${brand.name} products, reviews and buying guides.`;
    const canonicalUrl = `${environment.siteUrl}/brand/${brand.slug}`;

    this.seo.updatePageSeo({
      title,
      description,
      canonicalUrl,
      type: 'website',
      image: brand.logoUrl,
    });
    this.setBrandSchema(brand, canonicalUrl);
    this.setBreadcrumbSchema();
  }

  private setBrandSchema(brand: Brand, canonicalUrl: string): void {
    this.seo.setStructuredData(STRUCTURED_DATA_IDS.brand, this.structuredData.buildBrand(brand, canonicalUrl));
  }

  private setBreadcrumbSchema(): void {
    const items = [{ label: 'Home', url: '/' }, ...this.breadcrumbItems];
    this.seo.setStructuredData(STRUCTURED_DATA_IDS.breadcrumb, this.structuredData.buildBreadcrumbList(items));
  }
}

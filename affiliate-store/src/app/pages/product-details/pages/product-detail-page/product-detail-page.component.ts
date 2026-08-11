import { Component, OnDestroy, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { forkJoin, Subject } from 'rxjs';
import { takeUntil } from 'rxjs/operators';
import { environment } from '../../../../../environments/environment';
import { SeoService } from '../../../../core/services/seo.service';
import { STRUCTURED_DATA_IDS, StructuredDataService } from '../../../../core/services/structured-data.service';
import { BreadcrumbItem } from '../../../../shared/models/breadcrumb-item.model';
import { FaqItem } from '../../../../shared/models/faq-item.model';
import { Product } from '../../../../shared/models/product.model';
import { ProsConsItem } from '../../../../shared/models/pros-cons-item.model';
import { StoreContentSummary } from '../../../../shared/models/store-content-summary.model';
import { StoreProductDetail } from '../../models/store-product-detail.model';
import { ProductDetailService } from '../../services/product-detail.service';
import { RecentlyViewedService } from '../../services/recently-viewed.service';

@Component({
  selector: 'app-product-detail-page',
  templateUrl: './product-detail-page.component.html',
  styleUrl: './product-detail-page.component.scss',
  standalone: false,
})
export class ProductDetailPageComponent implements OnInit, OnDestroy {
  detail: StoreProductDetail | null = null;
  faqs: FaqItem[] = [];
  related: Product[] = [];
  buyingGuides: StoreContentSummary[] = [];
  comparisons: StoreContentSummary[] = [];

  loading = true;
  error = false;
  slug = '';

  private readonly destroy$ = new Subject<void>();

  constructor(
    private readonly route: ActivatedRoute,
    private readonly router: Router,
    private readonly productDetailService: ProductDetailService,
    private readonly recentlyViewedService: RecentlyViewedService,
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

  get product(): Product | null {
    return this.detail?.product ?? null;
  }

  get pros(): ProsConsItem[] {
    return this.detail?.prosAndCons.filter((item) => item.type === 'PRO') ?? [];
  }

  get cons(): ProsConsItem[] {
    return this.detail?.prosAndCons.filter((item) => item.type === 'CON') ?? [];
  }

  get breadcrumbItems(): BreadcrumbItem[] {
    if (!this.product) {
      return [];
    }
    return [{ label: 'Products', url: '/products' }, { label: this.product.name }];
  }

  get shareUrl(): string {
    return `${environment.siteUrl}/product/${this.slug}`;
  }

  retry(): void {
    this.load(this.slug);
  }

  private load(slug: string): void {
    this.loading = true;
    this.error = false;

    forkJoin({
      detail: this.productDetailService.getDetail(slug),
      faqs: this.productDetailService.getFaqs(slug),
      related: this.productDetailService.getRelated(slug),
      buyingGuides: this.productDetailService.getBuyingGuides(slug),
      comparisons: this.productDetailService.getComparisons(slug),
    })
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: ({ detail, faqs, related, buyingGuides, comparisons }) => {
          this.detail = detail;
          this.faqs = faqs;
          this.related = related;
          this.buyingGuides = buyingGuides;
          this.comparisons = comparisons;
          this.loading = false;
          this.recentlyViewedService.record(detail.product);
          this.updateSeo(detail.product);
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

  private updateSeo(product: Product): void {
    const title = `${product.name} — Review, Price & Features | ${environment.siteName}`;
    const description =
      product.shortDescription ?? `Discover ${product.name} features, specifications, pros, cons, rating and latest price.`;
    const canonicalUrl = `${environment.siteUrl}/product/${product.slug}`;

    this.seo.updatePageSeo({
      title,
      description,
      canonicalUrl,
      type: 'product',
      image: product.imageUrl,
    });

    this.seo.setStructuredData(STRUCTURED_DATA_IDS.product, this.structuredData.buildProduct(product, canonicalUrl));
    this.seo.setStructuredData(
      STRUCTURED_DATA_IDS.breadcrumb,
      this.structuredData.buildBreadcrumbList([{ label: 'Home', url: '/' }, ...this.breadcrumbItems]),
    );
    this.updateFaqSchema();
  }

  private updateFaqSchema(): void {
    if (this.faqs.length === 0) {
      this.seo.removeStructuredData(STRUCTURED_DATA_IDS.faq);
      return;
    }
    this.seo.setStructuredData(STRUCTURED_DATA_IDS.faq, this.structuredData.buildFaqPage(this.faqs));
  }
}

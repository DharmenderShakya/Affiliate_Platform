import { Component, OnDestroy, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { forkJoin, Subject } from 'rxjs';
import { takeUntil } from 'rxjs/operators';
import { environment } from '../../../../../environments/environment';
import { SeoService } from '../../../../core/services/seo.service';
import { STRUCTURED_DATA_IDS, StructuredDataService } from '../../../../core/services/structured-data.service';
import { BreadcrumbItem } from '../../../../shared/models/breadcrumb-item.model';
import { StoreContentSummary } from '../../../../shared/models/store-content-summary.model';
import { ComparisonProductView } from '../../models/comparison-product-view.model';
import { StoreComparisonDetail } from '../../models/store-comparison-detail.model';
import { StoreComparisonSummary } from '../../models/store-comparison-summary.model';
import { ComparisonService } from '../../services/comparison.service';

@Component({
  selector: 'app-comparison-detail',
  templateUrl: './comparison-detail.component.html',
  styleUrl: './comparison-detail.component.scss',
  standalone: false,
})
export class ComparisonDetailComponent implements OnInit, OnDestroy {
  comparison: StoreComparisonDetail | null = null;
  relatedComparisons: StoreComparisonSummary[] = [];
  relatedBuyingGuides: StoreContentSummary[] = [];
  relatedBlogs: StoreContentSummary[] = [];

  loading = true;
  error = false;
  slug = '';

  private readonly destroy$ = new Subject<void>();

  constructor(
    private readonly route: ActivatedRoute,
    private readonly router: Router,
    private readonly comparisonService: ComparisonService,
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

  get breadcrumbItems(): BreadcrumbItem[] {
    if (!this.comparison) {
      return [];
    }
    return [{ label: 'Comparisons', url: '/comparisons' }, { label: this.comparison.title }];
  }

  trackByProductId(_index: number, view: ComparisonProductView): string {
    return view.id;
  }

  trackBySectionId(_index: number, section: { id: string }): string {
    return section.id;
  }

  retry(): void {
    this.load(this.slug);
  }

  private load(slug: string): void {
    this.loading = true;
    this.error = false;

    this.comparisonService.getDetail(slug)
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: (comparison) => {
          this.comparison = comparison;
          this.loading = false;
          this.updateSeo(comparison);
          this.loadRelatedContent(slug);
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

  private loadRelatedContent(slug: string): void {
    forkJoin({
      related: this.comparisonService.getRelated(slug),
      buyingGuides: this.comparisonService.getBuyingGuides(slug),
      blogs: this.comparisonService.getBlogs(slug),
    })
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: ({ related, buyingGuides, blogs }) => {
          this.relatedComparisons = related;
          this.relatedBuyingGuides = buyingGuides;
          this.relatedBlogs = blogs;
        },
        error: () => {
          this.relatedComparisons = [];
          this.relatedBuyingGuides = [];
          this.relatedBlogs = [];
        },
      });
  }

  private updateSeo(comparison: StoreComparisonDetail): void {
    const title = `${comparison.title} — ${environment.siteName}`;
    const description = comparison.excerpt ?? `${comparison.title} — side-by-side comparison and buying advice.`;
    const canonicalUrl = `${environment.siteUrl}/comparison/${comparison.slug}`;

    this.seo.updatePageSeo({
      title,
      description,
      canonicalUrl,
      type: 'article',
      image: comparison.featuredImageUrl,
    });
    this.setArticleSchema(comparison, canonicalUrl);
    this.setBreadcrumbSchema(comparison);
    this.setProductSchema(comparison);
    this.setFaqSchema(comparison);
  }

  private setArticleSchema(comparison: StoreComparisonDetail, canonicalUrl: string): void {
    this.seo.setStructuredData(
      STRUCTURED_DATA_IDS.article,
      this.structuredData.buildArticle({
        type: 'Article',
        headline: comparison.title,
        description: comparison.excerpt,
        image: comparison.featuredImageUrl,
        authorName: comparison.authorName,
        publishedAt: comparison.publishedAt,
        updatedAt: comparison.updatedAt,
        canonicalUrl,
      }),
    );
  }

  private setBreadcrumbSchema(comparison: StoreComparisonDetail): void {
    const items = [{ label: 'Home', url: '/' }, { label: 'Comparisons', url: '/comparisons' }, { label: comparison.title }];
    this.seo.setStructuredData(STRUCTURED_DATA_IDS.breadcrumb, this.structuredData.buildBreadcrumbList(items));
  }

  private setProductSchema(comparison: StoreComparisonDetail): void {
    if (comparison.products.length === 0) {
      this.seo.removeStructuredData(STRUCTURED_DATA_IDS.itemList);
      return;
    }
    this.seo.setStructuredData(
      STRUCTURED_DATA_IDS.itemList,
      this.structuredData.buildFeaturedProductItemList(comparison.products.map((view) => view.product)),
    );
  }

  private setFaqSchema(comparison: StoreComparisonDetail): void {
    if (comparison.faqs.length === 0) {
      this.seo.removeStructuredData(STRUCTURED_DATA_IDS.faq);
      return;
    }
    this.seo.setStructuredData(STRUCTURED_DATA_IDS.faq, this.structuredData.buildFaqPage(comparison.faqs));
  }
}

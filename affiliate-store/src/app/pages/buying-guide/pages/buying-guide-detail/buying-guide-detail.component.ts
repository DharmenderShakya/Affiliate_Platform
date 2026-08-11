import { Component, OnDestroy, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { forkJoin, Subject } from 'rxjs';
import { takeUntil } from 'rxjs/operators';
import { environment } from '../../../../../environments/environment';
import { SeoService } from '../../../../core/services/seo.service';
import { STRUCTURED_DATA_IDS, StructuredDataService } from '../../../../core/services/structured-data.service';
import { BreadcrumbItem } from '../../../../shared/models/breadcrumb-item.model';
import { StoreContentSummary } from '../../../../shared/models/store-content-summary.model';
import { BuyingGuideProductView } from '../../models/buying-guide-product-view.model';
import { StoreBuyingGuideDetail } from '../../models/store-buying-guide-detail.model';
import { StoreBuyingGuideSummary } from '../../models/store-buying-guide-summary.model';
import { BuyingGuideService } from '../../services/buying-guide.service';

interface TocEntry {
  id: string;
  label: string;
}

@Component({
  selector: 'app-buying-guide-detail',
  templateUrl: './buying-guide-detail.component.html',
  styleUrl: './buying-guide-detail.component.scss',
  standalone: false,
})
export class BuyingGuideDetailComponent implements OnInit, OnDestroy {
  guide: StoreBuyingGuideDetail | null = null;
  relatedGuides: StoreBuyingGuideSummary[] = [];
  relatedComparisons: StoreContentSummary[] = [];
  relatedBlogs: StoreContentSummary[] = [];

  loading = true;
  error = false;
  slug = '';

  private readonly destroy$ = new Subject<void>();

  constructor(
    private readonly route: ActivatedRoute,
    private readonly router: Router,
    private readonly buyingGuideService: BuyingGuideService,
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
    if (!this.guide) {
      return [];
    }
    return [{ label: 'Buying Guides', url: '/buying-guides' }, { label: this.guide.title }];
  }

  get averageRating(): number | null {
    if (!this.guide) {
      return null;
    }
    const ratings = this.guide.products.map((view) => view.product.rating).filter((rating): rating is number => rating != null);
    if (ratings.length === 0) {
      return null;
    }
    const sum = ratings.reduce((a, b) => a + b, 0);
    return Math.round((sum / ratings.length) * 10) / 10;
  }

  /** Sticky affiliate recommendation area shows the top-ranked (lowest displayOrder) recommendation. */
  get topPick(): BuyingGuideProductView | null {
    return this.guide && this.guide.products.length > 0 ? this.guide.products[0] : null;
  }

  get tocEntries(): TocEntry[] {
    if (!this.guide) {
      return [];
    }
    const entries: TocEntry[] = [];
    if (this.guide.sections.length > 0) {
      entries.push({ id: 'guide-content', label: 'Overview' });
    }
    if (this.guide.products.length > 0) {
      entries.push({ id: 'recommended-products', label: 'Recommended Products' });
    }
    if (this.guide.products.length > 1) {
      entries.push({ id: 'comparison-table', label: 'Comparison Table' });
    }
    if (this.guide.expertReview) {
      entries.push({ id: 'expert-review', label: 'Expert Recommendations' });
    }
    if (this.guide.faqs.length > 0) {
      entries.push({ id: 'faq', label: 'FAQs' });
    }
    return entries;
  }

  retry(): void {
    this.load(this.slug);
  }

  rankOf(view: BuyingGuideProductView): number {
    return (this.guide?.products.findIndex((item) => item.id === view.id) ?? -1) + 1;
  }

  trackByProductId(_index: number, view: BuyingGuideProductView): string {
    return view.id;
  }

  trackBySectionId(_index: number, section: { id: string }): string {
    return section.id;
  }

  private load(slug: string): void {
    this.loading = true;
    this.error = false;

    this.buyingGuideService.getDetail(slug)
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: (guide) => {
          this.guide = guide;
          this.loading = false;
          this.updateSeo(guide);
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
      related: this.buyingGuideService.getRelated(slug),
      comparisons: this.buyingGuideService.getComparisons(slug),
      blogs: this.buyingGuideService.getBlogs(slug),
    })
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: ({ related, comparisons, blogs }) => {
          this.relatedGuides = related;
          this.relatedComparisons = comparisons;
          this.relatedBlogs = blogs;
        },
        error: () => {
          this.relatedGuides = [];
          this.relatedComparisons = [];
          this.relatedBlogs = [];
        },
      });
  }

  private updateSeo(guide: StoreBuyingGuideDetail): void {
    const title = `${guide.title} — ${environment.siteName}`;
    const description = guide.excerpt ?? `${guide.title} — expert recommendations and buying advice.`;
    const canonicalUrl = `${environment.siteUrl}/buying-guide/${guide.slug}`;

    this.seo.updatePageSeo({
      title,
      description,
      canonicalUrl,
      type: 'article',
      image: guide.featuredImageUrl,
    });
    this.setArticleSchema(guide, canonicalUrl);
    this.setBreadcrumbSchema(guide);
    this.setItemListSchema(guide);
    this.setFaqSchema(guide);
  }

  private setArticleSchema(guide: StoreBuyingGuideDetail, canonicalUrl: string): void {
    this.seo.setStructuredData(
      STRUCTURED_DATA_IDS.article,
      this.structuredData.buildArticle({
        type: 'Article',
        headline: guide.title,
        description: guide.excerpt,
        image: guide.featuredImageUrl,
        authorName: guide.authorName,
        publishedAt: guide.publishedAt,
        updatedAt: guide.updatedAt,
        canonicalUrl,
      }),
    );
  }

  private setBreadcrumbSchema(guide: StoreBuyingGuideDetail): void {
    const items = [{ label: 'Home', url: '/' }, { label: 'Buying Guides', url: '/buying-guides' }, { label: guide.title }];
    this.seo.setStructuredData(STRUCTURED_DATA_IDS.breadcrumb, this.structuredData.buildBreadcrumbList(items));
  }

  private setItemListSchema(guide: StoreBuyingGuideDetail): void {
    if (guide.products.length === 0) {
      this.seo.removeStructuredData(STRUCTURED_DATA_IDS.itemList);
      return;
    }
    this.seo.setStructuredData(
      STRUCTURED_DATA_IDS.itemList,
      this.structuredData.buildFeaturedProductItemList(guide.products.map((view) => view.product)),
    );
  }

  private setFaqSchema(guide: StoreBuyingGuideDetail): void {
    if (guide.faqs.length === 0) {
      this.seo.removeStructuredData(STRUCTURED_DATA_IDS.faq);
      return;
    }
    this.seo.setStructuredData(STRUCTURED_DATA_IDS.faq, this.structuredData.buildFaqPage(guide.faqs));
  }
}

import { Component, OnDestroy, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { forkJoin, Subject } from 'rxjs';
import { takeUntil } from 'rxjs/operators';
import { environment } from '../../../../../environments/environment';
import { SeoService } from '../../../../core/services/seo.service';
import { STRUCTURED_DATA_IDS, StructuredDataService } from '../../../../core/services/structured-data.service';
import { BreadcrumbItem } from '../../../../shared/models/breadcrumb-item.model';
import { Product } from '../../../../shared/models/product.model';
import { StoreContentSummary } from '../../../../shared/models/store-content-summary.model';
import { BlogTocEntry } from '../../models/blog-toc-entry.model';
import { StoreBlogDetail } from '../../models/store-blog-detail.model';
import { StoreBlogSummary } from '../../models/store-blog-summary.model';
import { BlogService } from '../../services/blog.service';

@Component({
  selector: 'app-blog-detail',
  templateUrl: './blog-detail.component.html',
  styleUrl: './blog-detail.component.scss',
  standalone: false,
})
export class BlogDetailComponent implements OnInit, OnDestroy {
  blog: StoreBlogDetail | null = null;
  relatedBlogs: StoreBlogSummary[] = [];
  relatedProducts: Product[] = [];
  relatedBuyingGuides: StoreContentSummary[] = [];
  relatedComparisons: StoreContentSummary[] = [];
  tocEntries: BlogTocEntry[] = [];

  loading = true;
  error = false;
  slug = '';

  private readonly destroy$ = new Subject<void>();

  constructor(
    private readonly route: ActivatedRoute,
    private readonly router: Router,
    private readonly blogService: BlogService,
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
    if (!this.blog) {
      return [];
    }
    return [{ label: 'Blog', url: '/blog' }, { label: this.blog.title }];
  }

  get shareUrl(): string {
    return `${environment.siteUrl}/blog/${this.slug}`;
  }

  onTocGenerated(entries: BlogTocEntry[]): void {
    this.tocEntries = entries;
  }

  retry(): void {
    this.load(this.slug);
  }

  private load(slug: string): void {
    this.loading = true;
    this.error = false;

    this.blogService.getDetail(slug)
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: (blog) => {
          this.blog = blog;
          this.loading = false;
          this.updateSeo(blog);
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
      related: this.blogService.getRelated(slug),
      products: this.blogService.getProducts(slug),
      buyingGuides: this.blogService.getBuyingGuides(slug),
      comparisons: this.blogService.getComparisons(slug),
    })
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: ({ related, products, buyingGuides, comparisons }) => {
          this.relatedBlogs = related;
          this.relatedProducts = products;
          this.relatedBuyingGuides = buyingGuides;
          this.relatedComparisons = comparisons;
        },
        error: () => {
          this.relatedBlogs = [];
          this.relatedProducts = [];
          this.relatedBuyingGuides = [];
          this.relatedComparisons = [];
        },
      });
  }

  private updateSeo(blog: StoreBlogDetail): void {
    const title = `${blog.title} — ${environment.siteName}`;
    const description = blog.excerpt ?? `${blog.title} — read the full article.`;
    const canonicalUrl = `${environment.siteUrl}/blog/${blog.slug}`;

    this.seo.updatePageSeo({
      title,
      description,
      canonicalUrl,
      type: 'article',
      image: blog.featuredImageUrl,
    });
    this.setArticleSchema(blog, canonicalUrl);
    this.setBreadcrumbSchema(blog);
    this.setFaqSchema(blog);
  }

  private setArticleSchema(blog: StoreBlogDetail, canonicalUrl: string): void {
    this.seo.setStructuredData(
      STRUCTURED_DATA_IDS.article,
      this.structuredData.buildArticle({
        type: 'BlogPosting',
        headline: blog.title,
        description: blog.excerpt,
        image: blog.featuredImageUrl,
        authorName: blog.authorName,
        publishedAt: blog.publishedAt,
        updatedAt: blog.updatedAt,
        canonicalUrl,
      }),
    );
  }

  private setBreadcrumbSchema(blog: StoreBlogDetail): void {
    const items = [{ label: 'Home', url: '/' }, { label: 'Blog', url: '/blog' }, { label: blog.title }];
    this.seo.setStructuredData(STRUCTURED_DATA_IDS.breadcrumb, this.structuredData.buildBreadcrumbList(items));
  }

  private setFaqSchema(blog: StoreBlogDetail): void {
    if (blog.faqs.length === 0) {
      this.seo.removeStructuredData(STRUCTURED_DATA_IDS.faq);
      return;
    }
    this.seo.setStructuredData(STRUCTURED_DATA_IDS.faq, this.structuredData.buildFaqPage(blog.faqs));
  }
}

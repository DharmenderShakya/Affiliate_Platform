import { Component, OnDestroy, OnInit } from '@angular/core';
import { ActivatedRoute, Params, Router } from '@angular/router';
import { Subject } from 'rxjs';
import { takeUntil } from 'rxjs/operators';
import { environment } from '../../../../../environments/environment';
import { SeoService } from '../../../../core/services/seo.service';
import { STRUCTURED_DATA_IDS, StructuredDataService } from '../../../../core/services/structured-data.service';
import { StoreCategorySummary } from '../../../../shared/models/store-category-summary.model';
import { StoreCategoryService } from '../../../product-list/services/store-category.service';
import {
  BUYING_GUIDE_PAGE_SIZE,
  BuyingGuideSearchFilter,
  createDefaultBuyingGuideFilter,
} from '../../models/buying-guide-search-filter.model';
import { StoreBuyingGuideSummary } from '../../models/store-buying-guide-summary.model';
import { BuyingGuideService } from '../../services/buying-guide.service';

interface SortOption {
  value: string;
  label: string;
}

const FEATURED_LIMIT = 4;

@Component({
  selector: 'app-buying-guide-list',
  templateUrl: './buying-guide-list.component.html',
  styleUrl: './buying-guide-list.component.scss',
  standalone: false,
})
export class BuyingGuideListComponent implements OnInit, OnDestroy {
  readonly sortOptions: SortOption[] = [
    { value: 'newest', label: 'Newest' },
    { value: 'popularity', label: 'Most Popular' },
    { value: 'rating', label: 'Highest Rated' },
    { value: 'az', label: 'Name: A-Z' },
    { value: 'za', label: 'Name: Z-A' },
  ];

  filter: BuyingGuideSearchFilter = createDefaultBuyingGuideFilter();
  searchTerm = '';
  guides: StoreBuyingGuideSummary[] = [];
  featuredGuides: StoreBuyingGuideSummary[] = [];
  categories: StoreCategorySummary[] = [];
  totalPages = 0;
  totalElements = 0;
  loading = true;
  error = false;

  private readonly destroy$ = new Subject<void>();

  constructor(
    private readonly route: ActivatedRoute,
    private readonly router: Router,
    private readonly buyingGuideService: BuyingGuideService,
    private readonly categoryService: StoreCategoryService,
    private readonly seo: SeoService,
    private readonly structuredData: StructuredDataService,
  ) {}

  ngOnInit(): void {
    this.categoryService.list().pipe(takeUntil(this.destroy$)).subscribe({
      next: (categories) => (this.categories = categories),
      error: () => (this.categories = []),
    });

    this.loadFeatured();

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
    return !!(this.filter.search || this.filter.category || this.filter.sort);
  }

  onSearchSubmit(): void {
    this.navigateWithFilter({ search: this.searchTerm || undefined, page: 0 });
  }

  onCategoryChange(categorySlug: string): void {
    this.navigateWithFilter({ category: categorySlug || undefined, page: 0 });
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

  private navigateWithFilter(patch: Partial<BuyingGuideSearchFilter>): void {
    const merged: BuyingGuideSearchFilter = { ...this.filter, ...patch };
    this.router.navigate([], { relativeTo: this.route, queryParams: this.toQueryParams(merged) });
  }

  private load(): void {
    this.loading = true;
    this.error = false;

    this.buyingGuideService.list(this.filter)
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: (result) => {
          this.guides = result.content;
          this.totalPages = result.totalPages;
          this.totalElements = result.totalElements;
          this.loading = false;
          this.updateSeo();
        },
        error: () => {
          this.guides = [];
          this.loading = false;
          this.error = true;
        },
      });
  }

  // One extra call, made once on init (not refetched on every filter/page
  // change) - keeps the "avoid unnecessary API calls" requirement while
  // still surfacing featured guides, which has no dedicated endpoint.
  private loadFeatured(): void {
    this.buyingGuideService.list({ sort: 'newest', page: 0, size: 20 })
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: (result) => (this.featuredGuides = result.content.filter((guide) => guide.featured).slice(0, FEATURED_LIMIT)),
        error: () => (this.featuredGuides = []),
      });
  }

  private updateSeo(): void {
    const title = `Buying Guides — ${environment.siteName}`;
    const description = 'Expert buying guides with hand-picked product recommendations, comparison tables and buying advice.';
    const canonicalUrl = `${environment.siteUrl}/buying-guides`;

    this.seo.updatePageSeo({ title, description, canonicalUrl, type: 'website' });
    this.setBreadcrumbSchema();
    this.setItemListSchema();
  }

  private setBreadcrumbSchema(): void {
    this.seo.setStructuredData(
      STRUCTURED_DATA_IDS.breadcrumb,
      this.structuredData.buildBreadcrumbList([{ label: 'Home', url: '/' }, { label: 'Buying Guides', url: '/buying-guides' }]),
    );
  }

  private setItemListSchema(): void {
    if (this.guides.length === 0) {
      this.seo.removeStructuredData(STRUCTURED_DATA_IDS.itemList);
      return;
    }
    this.seo.setStructuredData(
      STRUCTURED_DATA_IDS.itemList,
      this.structuredData.buildContentItemList(this.guides, '/buying-guide', this.filter.page * this.filter.size),
    );
  }

  private toQueryParams(filter: BuyingGuideSearchFilter): Params {
    const params: Params = {};
    if (filter.search) params['search'] = filter.search;
    if (filter.category) params['category'] = filter.category;
    if (filter.sort) params['sort'] = filter.sort;
    if (filter.page > 0) params['page'] = filter.page;
    if (filter.size !== BUYING_GUIDE_PAGE_SIZE) params['size'] = filter.size;
    return params;
  }

  private parseFilter(params: Params): BuyingGuideSearchFilter {
    return {
      search: params['search'] || undefined,
      category: params['category'] || undefined,
      sort: params['sort'] || undefined,
      page: params['page'] ? Number(params['page']) : 0,
      size: params['size'] ? Number(params['size']) : BUYING_GUIDE_PAGE_SIZE,
    };
  }
}

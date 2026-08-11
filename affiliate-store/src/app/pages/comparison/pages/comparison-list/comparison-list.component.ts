import { Component, OnDestroy, OnInit } from '@angular/core';
import { ActivatedRoute, Params, Router } from '@angular/router';
import { Subject } from 'rxjs';
import { takeUntil } from 'rxjs/operators';
import { environment } from '../../../../../environments/environment';
import { StoreBrandService } from '../../../../core/services/store-brand.service';
import { SeoService } from '../../../../core/services/seo.service';
import { STRUCTURED_DATA_IDS, StructuredDataService } from '../../../../core/services/structured-data.service';
import { StoreBrandSummary } from '../../../../shared/models/store-brand-summary.model';
import { StoreCategorySummary } from '../../../../shared/models/store-category-summary.model';
import { StoreCategoryService } from '../../../product-list/services/store-category.service';
import {
  COMPARISON_PAGE_SIZE,
  ComparisonSearchFilter,
  createDefaultComparisonFilter,
} from '../../models/comparison-search-filter.model';
import { StoreComparisonSummary } from '../../models/store-comparison-summary.model';
import { ComparisonService } from '../../services/comparison.service';

interface SortOption {
  value: string;
  label: string;
}

const FEATURED_LIMIT = 4;

@Component({
  selector: 'app-comparison-list',
  templateUrl: './comparison-list.component.html',
  styleUrl: './comparison-list.component.scss',
  standalone: false,
})
export class ComparisonListComponent implements OnInit, OnDestroy {
  readonly sortOptions: SortOption[] = [
    { value: 'newest', label: 'Newest' },
    { value: 'popularity', label: 'Most Popular' },
    { value: 'rating', label: 'Highest Rated' },
    { value: 'az', label: 'Name: A-Z' },
    { value: 'za', label: 'Name: Z-A' },
  ];

  filter: ComparisonSearchFilter = createDefaultComparisonFilter();
  searchTerm = '';
  comparisons: StoreComparisonSummary[] = [];
  featuredComparisons: StoreComparisonSummary[] = [];
  categories: StoreCategorySummary[] = [];
  brands: StoreBrandSummary[] = [];
  totalPages = 0;
  totalElements = 0;
  loading = true;
  error = false;

  private readonly destroy$ = new Subject<void>();

  constructor(
    private readonly route: ActivatedRoute,
    private readonly router: Router,
    private readonly comparisonService: ComparisonService,
    private readonly categoryService: StoreCategoryService,
    private readonly brandService: StoreBrandService,
    private readonly seo: SeoService,
    private readonly structuredData: StructuredDataService,
  ) {}

  ngOnInit(): void {
    this.categoryService.list().pipe(takeUntil(this.destroy$)).subscribe({
      next: (categories) => (this.categories = categories),
      error: () => (this.categories = []),
    });

    this.brandService.list().pipe(takeUntil(this.destroy$)).subscribe({
      next: (brands) => (this.brands = brands),
      error: () => (this.brands = []),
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
    return !!(this.filter.search || this.filter.category || this.filter.brand || this.filter.sort);
  }

  onSearchSubmit(): void {
    this.navigateWithFilter({ search: this.searchTerm || undefined, page: 0 });
  }

  onCategoryChange(categorySlug: string): void {
    this.navigateWithFilter({ category: categorySlug || undefined, page: 0 });
  }

  onBrandChange(brandSlug: string): void {
    this.navigateWithFilter({ brand: brandSlug || undefined, page: 0 });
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

  private navigateWithFilter(patch: Partial<ComparisonSearchFilter>): void {
    const merged: ComparisonSearchFilter = { ...this.filter, ...patch };
    this.router.navigate([], { relativeTo: this.route, queryParams: this.toQueryParams(merged) });
  }

  private load(): void {
    this.loading = true;
    this.error = false;

    this.comparisonService.list(this.filter)
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: (result) => {
          this.comparisons = result.content;
          this.totalPages = result.totalPages;
          this.totalElements = result.totalElements;
          this.loading = false;
          this.updateSeo();
        },
        error: () => {
          this.comparisons = [];
          this.loading = false;
          this.error = true;
        },
      });
  }

  // One extra call, made once on init (not refetched on every filter/page
  // change) - keeps the "avoid unnecessary API calls" requirement while
  // still surfacing featured comparisons, which has no dedicated endpoint.
  private loadFeatured(): void {
    this.comparisonService.list({ sort: 'newest', page: 0, size: 20 })
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: (result) => (this.featuredComparisons = result.content.filter((c) => c.featured).slice(0, FEATURED_LIMIT)),
        error: () => (this.featuredComparisons = []),
      });
  }

  private updateSeo(): void {
    const title = `Product Comparisons — ${environment.siteName}`;
    const description = 'Side-by-side product comparisons with expert winners, scores, and buying advice.';
    const canonicalUrl = `${environment.siteUrl}/comparisons`;

    this.seo.updatePageSeo({ title, description, canonicalUrl, type: 'website' });
    this.setBreadcrumbSchema();
    this.setItemListSchema();
  }

  private setBreadcrumbSchema(): void {
    this.seo.setStructuredData(
      STRUCTURED_DATA_IDS.breadcrumb,
      this.structuredData.buildBreadcrumbList([{ label: 'Home', url: '/' }, { label: 'Comparisons', url: '/comparisons' }]),
    );
  }

  private setItemListSchema(): void {
    if (this.comparisons.length === 0) {
      this.seo.removeStructuredData(STRUCTURED_DATA_IDS.itemList);
      return;
    }
    this.seo.setStructuredData(
      STRUCTURED_DATA_IDS.itemList,
      this.structuredData.buildContentItemList(this.comparisons, '/comparison', this.filter.page * this.filter.size),
    );
  }

  private toQueryParams(filter: ComparisonSearchFilter): Params {
    const params: Params = {};
    if (filter.search) params['search'] = filter.search;
    if (filter.category) params['category'] = filter.category;
    if (filter.brand) params['brand'] = filter.brand;
    if (filter.sort) params['sort'] = filter.sort;
    if (filter.page > 0) params['page'] = filter.page;
    if (filter.size !== COMPARISON_PAGE_SIZE) params['size'] = filter.size;
    return params;
  }

  private parseFilter(params: Params): ComparisonSearchFilter {
    return {
      search: params['search'] || undefined,
      category: params['category'] || undefined,
      brand: params['brand'] || undefined,
      sort: params['sort'] || undefined,
      page: params['page'] ? Number(params['page']) : 0,
      size: params['size'] ? Number(params['size']) : COMPARISON_PAGE_SIZE,
    };
  }
}

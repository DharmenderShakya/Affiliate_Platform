import { Component, OnDestroy, OnInit } from '@angular/core';
import { ActivatedRoute, Params, Router } from '@angular/router';
import { forkJoin, of, Subject } from 'rxjs';
import { catchError, switchMap, takeUntil } from 'rxjs/operators';
import { environment } from '../../../../environments/environment';
import { SeoService } from '../../../core/services/seo.service';
import { StoreBrandService } from '../../../core/services/store-brand.service';
import { BreadcrumbItem } from '../../../shared/models/breadcrumb-item.model';
import { StoreBrandSummary } from '../../../shared/models/store-brand-summary.model';
import { StoreCategorySummary } from '../../../shared/models/store-category-summary.model';
import { Availability } from '../../../pages/product-list/models/product-filter.model';
import { StoreCategoryService } from '../../../pages/product-list/services/store-category.service';
import { SearchResponse } from '../../models/search-response.model';
import {
  DEFAULT_SEARCH_PAGE_SIZE,
  DEFAULT_SEARCH_SORT,
  SearchQueryParams,
} from '../../models/search-query-params.model';
import { SearchContentTypeFilter } from '../../models/search-result-type.model';
import { SearchService } from '../../services/search.service';

const VALID_TYPES: SearchContentTypeFilter[] = [
  'all',
  'products',
  'brands',
  'categories',
  'blogs',
  'buying-guides',
  'comparisons',
];

/**
 * The /search?q=... results page. State lives entirely in the URL's query
 * params (q/type/category/brand/minPrice/maxPrice/rating/availability/
 * discount/sort/page/size) so the page is bookmarkable/shareable and
 * survives a refresh or back/forward navigation — same pattern as
 * ProductListingPageBase, adapted for a multi-content-type result set.
 */
@Component({
  selector: 'app-search-results',
  templateUrl: './search-results.component.html',
  styleUrl: './search-results.component.scss',
  standalone: false,
})
export class SearchResultsComponent implements OnInit, OnDestroy {
  params: SearchQueryParams = { q: '', type: 'all', sort: DEFAULT_SEARCH_SORT, page: 0, size: DEFAULT_SEARCH_PAGE_SIZE };
  response: SearchResponse | null = null;
  categories: StoreCategorySummary[] = [];
  brands: StoreBrandSummary[] = [];
  loading = true;
  error = false;
  mobileFiltersOpen = false;

  private readonly destroy$ = new Subject<void>();

  constructor(
    private readonly route: ActivatedRoute,
    private readonly router: Router,
    private readonly searchService: SearchService,
    private readonly categoryService: StoreCategoryService,
    private readonly brandService: StoreBrandService,
    private readonly seo: SeoService,
  ) {}

  ngOnInit(): void {
    forkJoin({
      categories: this.categoryService.list(),
      brands: this.brandService.list(),
    })
      .pipe(takeUntil(this.destroy$))
      .subscribe(({ categories, brands }) => {
        this.categories = categories;
        this.brands = brands;
      });

    this.route.queryParams
      .pipe(
        switchMap((queryParams) => {
          this.params = this.parseParams(queryParams);
          this.loading = true;
          this.error = false;
          this.mobileFiltersOpen = false;
          this.updateSeo();

          return this.searchService.search(this.params).pipe(
            catchError(() => {
              this.error = true;
              this.loading = false;
              return of(null);
            }),
          );
        }),
        takeUntil(this.destroy$),
      )
      .subscribe((response) => {
        if (!response) {
          return;
        }
        this.response = response;
        this.loading = false;
        this.updateSeo();
      });
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  get breadcrumbItems(): BreadcrumbItem[] {
    return [{ label: this.params.q ? `Search results for "${this.params.q}"` : 'Search' }];
  }

  get hasQuery(): boolean {
    return !!this.params.q;
  }

  get isEmpty(): boolean {
    return !this.loading && !this.error && this.hasQuery && (this.response?.totalResults ?? 0) === 0;
  }

  get showFilterPanel(): boolean {
    return this.params.type === 'all' || this.params.type === 'products';
  }

  get activeGroup() {
    if (!this.response) {
      return null;
    }
    switch (this.params.type) {
      case 'products':
        return this.response.products;
      case 'brands':
        return this.response.brands;
      case 'categories':
        return this.response.categories;
      case 'blogs':
        return this.response.blogs;
      case 'buying-guides':
        return this.response.buyingGuides;
      case 'comparisons':
        return this.response.comparisons;
      default:
        return null;
    }
  }

  get tabCounts(): Partial<Record<SearchContentTypeFilter, number>> {
    if (!this.response) {
      return {};
    }
    return {
      products: this.response.products?.totalElements,
      brands: this.response.brands?.totalElements,
      categories: this.response.categories?.totalElements,
      blogs: this.response.blogs?.totalElements,
      'buying-guides': this.response.buyingGuides?.totalElements,
      comparisons: this.response.comparisons?.totalElements,
    };
  }

  onTypeChange(type: SearchContentTypeFilter): void {
    this.navigateWithParams({
      type,
      sort: DEFAULT_SEARCH_SORT,
      page: 0,
      minPrice: undefined,
      maxPrice: undefined,
      rating: undefined,
      availability: undefined,
      discount: undefined,
    });
  }

  onFilterChange(patch: Partial<SearchQueryParams>): void {
    this.navigateWithParams({ ...patch, page: 0 });
  }

  onSortChange(sort: string): void {
    this.navigateWithParams({ sort, page: 0 });
  }

  onPageChange(page: number): void {
    this.navigateWithParams({ page });
  }

  onSizeChange(size: number): void {
    this.navigateWithParams({ size, page: 0 });
  }

  clearAllFilters(): void {
    this.navigateWithParams({
      category: undefined,
      brand: undefined,
      minPrice: undefined,
      maxPrice: undefined,
      rating: undefined,
      availability: undefined,
      discount: undefined,
      page: 0,
    });
  }

  openMobileFilters(): void {
    this.mobileFiltersOpen = true;
  }

  closeMobileFilters(): void {
    this.mobileFiltersOpen = false;
  }

  retry(): void {
    this.loading = true;
    this.error = false;
    this.searchService
      .search(this.params)
      .pipe(
        catchError(() => {
          this.error = true;
          this.loading = false;
          return of(null);
        }),
        takeUntil(this.destroy$),
      )
      .subscribe((response) => {
        if (!response) {
          return;
        }
        this.response = response;
        this.loading = false;
      });
  }

  private navigateWithParams(patch: Partial<SearchQueryParams>): void {
    const merged: SearchQueryParams = { ...this.params, ...patch };
    this.router.navigate([], { relativeTo: this.route, queryParams: this.toQueryParams(merged) });
  }

  private updateSeo(): void {
    const q = this.params.q;
    const total = this.response?.totalResults;
    const titleText = q ? `Search results for "${q}" — ${environment.siteName}` : `Search — ${environment.siteName}`;
    const description = q
      ? `${total ?? 'Browse'} results for "${q}" across products, brands, categories, blogs, buying guides and comparisons on ${environment.siteName}.`
      : `Search our full catalog of products, brands, categories, blogs, buying guides and comparisons on ${environment.siteName}.`;

    const canonicalPath = q ? `/search?q=${encodeURIComponent(q)}` : '/search';

    // Internal search results are intentionally kept out of the index — see spec section 12 (SEO).
    this.seo.updatePageSeo({
      title: titleText,
      description,
      canonicalUrl: `${environment.siteUrl}${canonicalPath}`,
      robots: 'noindex, follow',
      type: 'website',
    });
  }

  private toQueryParams(params: SearchQueryParams): Params {
    const query: Params = {};

    if (params.q) query['q'] = params.q;
    if (params.type && params.type !== 'all') query['type'] = params.type;
    if (params.category) query['category'] = params.category;
    if (params.brand) query['brand'] = params.brand;
    if (params.minPrice != null) query['minPrice'] = params.minPrice;
    if (params.maxPrice != null) query['maxPrice'] = params.maxPrice;
    if (params.rating != null) query['rating'] = params.rating;
    if (params.availability) query['availability'] = params.availability;
    if (params.discount) query['discount'] = true;
    if (params.sort && params.sort !== DEFAULT_SEARCH_SORT) query['sort'] = params.sort;
    if (params.page > 0) query['page'] = params.page;
    if (params.size !== DEFAULT_SEARCH_PAGE_SIZE) query['size'] = params.size;

    return query;
  }

  private parseParams(queryParams: Params): SearchQueryParams {
    const type = VALID_TYPES.includes(queryParams['type']) ? (queryParams['type'] as SearchContentTypeFilter) : 'all';

    return {
      q: queryParams['q'] || '',
      type,
      category: queryParams['category'] || undefined,
      brand: queryParams['brand'] || undefined,
      minPrice: queryParams['minPrice'] ? Number(queryParams['minPrice']) : undefined,
      maxPrice: queryParams['maxPrice'] ? Number(queryParams['maxPrice']) : undefined,
      rating: queryParams['rating'] ? Number(queryParams['rating']) : undefined,
      availability: (queryParams['availability'] as Availability) || undefined,
      discount: queryParams['discount'] === 'true' ? true : undefined,
      sort: queryParams['sort'] || DEFAULT_SEARCH_SORT,
      page: queryParams['page'] ? Number(queryParams['page']) : 0,
      size: queryParams['size'] ? Number(queryParams['size']) : DEFAULT_SEARCH_PAGE_SIZE,
    };
  }
}

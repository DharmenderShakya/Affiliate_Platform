import { Directive, OnDestroy, OnInit } from '@angular/core';
import { ActivatedRoute, Params, Router } from '@angular/router';
import { forkJoin, Observable, Subject } from 'rxjs';
import { takeUntil } from 'rxjs/operators';
import { environment } from '../../../../environments/environment';
import { SeoService } from '../../../core/services/seo.service';
import { STRUCTURED_DATA_IDS, StructuredDataService } from '../../../core/services/structured-data.service';
import { BreadcrumbItem } from '../../../shared/models/breadcrumb-item.model';
import { PagedResponse } from '../../../shared/models/paged-response.model';
import { Product } from '../../../shared/models/product.model';
import { StoreBrandSummary } from '../../../shared/models/store-brand-summary.model';
import { StoreCategorySummary } from '../../../shared/models/store-category-summary.model';
import { Availability, createDefaultFilter, DEFAULT_PAGE_SIZE, ProductFilter } from '../models/product-filter.model';
import { DEFAULT_SORT } from '../models/sort-option.model';
import { ProductCatalogService } from '../services/product-catalog.service';
import { StoreBrandService } from '../../../core/services/store-brand.service';
import { StoreCategoryService } from '../services/store-category.service';

/**
 * Shared data-fetching/URL-sync/SEO logic for the four listing pages
 * (general/category/brand/search). Each page implements the four
 * abstracts below; everything else (filter <-> query params, pagination,
 * sort, SEO tags, JSON-LD) lives here once instead of four times.
 */
@Directive()
export abstract class ProductListingPageBase implements OnInit, OnDestroy {
  products: Product[] = [];
  loading = true;
  error = false;
  totalElements = 0;
  totalPages = 0;
  filter: ProductFilter = createDefaultFilter();
  categories: StoreCategorySummary[] = [];
  brands: StoreBrandSummary[] = [];

  protected readonly destroy$ = new Subject<void>();

  protected constructor(
    protected readonly route: ActivatedRoute,
    protected readonly router: Router,
    protected readonly catalogService: ProductCatalogService,
    protected readonly categoryService: StoreCategoryService,
    protected readonly brandService: StoreBrandService,
    protected readonly seo: SeoService,
    protected readonly structuredData: StructuredDataService,
  ) {}

  abstract get pageTitle(): string;
  abstract get breadcrumbItems(): BreadcrumbItem[];
  protected abstract fetchProducts(filter: ProductFilter): Observable<PagedResponse<Product>>;
  protected abstract seoTitle(): string;
  protected abstract seoDescription(): string;
  protected abstract canonicalPath(): string;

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

    this.paramSource()
      .pipe(takeUntil(this.destroy$))
      .subscribe((params) => {
        this.filter = this.parseFilter(params);
        this.loadProducts();
        this.updateSeo();
      });
  }

  /**
   * Source of query params to react to. Category/brand pages override this
   * to also react to the route's :slug param (see combineLatest usage
   * there) — everything else about param handling stays shared here.
   */
  protected paramSource(): Observable<Params> {
    return this.route.queryParams;
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  onFilterChange(patch: Partial<ProductFilter>): void {
    this.navigateWithFilter({ ...patch, page: 0 });
  }

  onPageChange(page: number): void {
    this.navigateWithFilter({ page });
  }

  onSizeChange(size: number): void {
    this.navigateWithFilter({ size, page: 0 });
  }

  onSortChange(sort: string): void {
    this.navigateWithFilter({ sort, page: 0 });
  }

  onSearchSubmit(term: string): void {
    this.router.navigate(['/search'], { queryParams: { search: term } });
  }

  retry(): void {
    this.loadProducts();
  }

  protected loadProducts(): void {
    this.loading = true;
    this.error = false;

    this.fetchProducts(this.filter)
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: (result) => {
          this.products = result.content;
          this.totalElements = result.totalElements;
          this.totalPages = result.totalPages;
          this.loading = false;
          this.setProductListSchema();
        },
        error: (err: { status?: number }) => {
          if (err.status === 404) {
            this.router.navigateByUrl('/not-found', { replaceUrl: true });
            return;
          }
          this.loading = false;
          this.error = true;
        },
      });
  }

  protected navigateWithFilter(patch: Partial<ProductFilter>): void {
    const merged: ProductFilter = { ...this.filter, ...patch };
    this.router.navigate([], { relativeTo: this.route, queryParams: this.toQueryParams(merged) });
  }

  protected updateSeo(): void {
    const title = this.seoTitle();
    const description = this.seoDescription();

    this.seo.updatePageSeo({
      title,
      description,
      canonicalUrl: `${environment.siteUrl}${this.canonicalPath()}`,
      type: 'website',
    });
    this.setBreadcrumbSchema();
  }

  protected setProductListSchema(): void {
    if (this.products.length === 0) {
      this.seo.removeStructuredData(STRUCTURED_DATA_IDS.productList);
      return;
    }
    this.seo.setStructuredData(
      STRUCTURED_DATA_IDS.productList,
      this.structuredData.buildProductItemList(this.products, this.filter.page * this.filter.size),
    );
  }

  private setBreadcrumbSchema(): void {
    const items = [{ label: 'Home', url: '/' }, ...this.breadcrumbItems];
    this.seo.setStructuredData(STRUCTURED_DATA_IDS.breadcrumb, this.structuredData.buildBreadcrumbList(items));
  }

  private toQueryParams(filter: ProductFilter): Params {
    const params: Params = {};

    if (filter.search) params['search'] = filter.search;
    if (filter.category) params['category'] = filter.category;
    if (filter.brand) params['brand'] = filter.brand;
    if (filter.minPrice != null) params['minPrice'] = filter.minPrice;
    if (filter.maxPrice != null) params['maxPrice'] = filter.maxPrice;
    if (filter.rating != null) params['rating'] = filter.rating;
    if (filter.availability) params['availability'] = filter.availability;
    if (filter.discount) params['discount'] = true;
    if (filter.featured) params['featured'] = true;
    if (filter.trending) params['trending'] = true;
    if (filter.bestSeller) params['bestSeller'] = true;
    if (filter.sort && filter.sort !== DEFAULT_SORT) params['sort'] = filter.sort;
    if (filter.page > 0) params['page'] = filter.page;
    if (filter.size !== DEFAULT_PAGE_SIZE) params['size'] = filter.size;

    return params;
  }

  private parseFilter(params: Params): ProductFilter {
    return {
      search: params['search'] || undefined,
      category: params['category'] || undefined,
      brand: params['brand'] || undefined,
      minPrice: params['minPrice'] ? Number(params['minPrice']) : undefined,
      maxPrice: params['maxPrice'] ? Number(params['maxPrice']) : undefined,
      rating: params['rating'] ? Number(params['rating']) : undefined,
      availability: (params['availability'] as Availability) || undefined,
      discount: params['discount'] === 'true' ? true : undefined,
      featured: params['featured'] === 'true' ? true : undefined,
      trending: params['trending'] === 'true' ? true : undefined,
      bestSeller: params['bestSeller'] === 'true' ? true : undefined,
      sort: params['sort'] || DEFAULT_SORT,
      page: params['page'] ? Number(params['page']) : 0,
      size: params['size'] ? Number(params['size']) : DEFAULT_PAGE_SIZE,
    };
  }
}

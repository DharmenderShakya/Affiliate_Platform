import { Injectable } from '@angular/core';
import { forkJoin, Observable, of } from 'rxjs';
import { catchError, map, shareReplay } from 'rxjs/operators';
import { StoreBrandService } from '../../core/services/store-brand.service';
import { PagedResponse } from '../../shared/models/paged-response.model';
import { Product } from '../../shared/models/product.model';
import { StoreBrandSummary } from '../../shared/models/store-brand-summary.model';
import { StoreCategorySummary } from '../../shared/models/store-category-summary.model';
import { BlogService } from '../../pages/blog/services/blog.service';
import { StoreBlogSummary } from '../../pages/blog/models/store-blog-summary.model';
import { BuyingGuideService } from '../../pages/buying-guide/services/buying-guide.service';
import { StoreBuyingGuideSummary } from '../../pages/buying-guide/models/store-buying-guide-summary.model';
import { ComparisonService } from '../../pages/comparison/services/comparison.service';
import { StoreComparisonSummary } from '../../pages/comparison/models/store-comparison-summary.model';
import { ProductCatalogService } from '../../pages/product-list/services/product-catalog.service';
import { StoreCategoryService } from '../../pages/product-list/services/store-category.service';
import { SearchResultGroup, SearchResponse, emptySearchResponse } from '../models/search-response.model';
import { SEARCH_PREVIEW_SIZE, SearchQueryParams } from '../models/search-query-params.model';
import { SearchSuggestion } from '../models/search-suggestion.model';

const SUGGESTION_LIMIT_PRIMARY = 4;
const SUGGESTION_LIMIT_SECONDARY = 3;
const SUGGESTION_TOTAL_CAP = 10;
const MIN_SUGGESTION_LENGTH = 2;

/**
 * affiliate-api has no single unified `/store/search` (or `/search/
 * suggestions`) endpoint — every content type only exposes its own
 * `search`/`list` query param on its own storefront controller (see
 * StoreProductController#search, StoreBlogController#list,
 * StoreComparisonController#list, StoreBuyingGuideController#list) and
 * brands/categories are flat, unpaginated, unsearchable lists
 * (StoreBrandController#list, StoreCategoryController#list).
 *
 * Rather than inventing a backend endpoint, this service fans out to the
 * real per-type endpoints in parallel (forkJoin) and aggregates the
 * results client-side — a federated search over the existing surface. One
 * source failing (catchError -> null/empty) never fails the whole search.
 */
@Injectable({
  providedIn: 'root',
})
export class SearchService {
  /** Brands/categories have no backend search — cache the flat lists once and filter client-side. */
  private readonly brands$: Observable<StoreBrandSummary[]>;
  private readonly categories$: Observable<StoreCategorySummary[]>;

  constructor(
    private readonly productCatalogService: ProductCatalogService,
    private readonly blogService: BlogService,
    private readonly comparisonService: ComparisonService,
    private readonly buyingGuideService: BuyingGuideService,
    private readonly brandService: StoreBrandService,
    private readonly categoryService: StoreCategoryService,
  ) {
    this.brands$ = this.brandService.list().pipe(shareReplay(1));
    this.categories$ = this.categoryService.list().pipe(shareReplay(1));
  }

  search(params: SearchQueryParams): Observable<SearchResponse> {
    const q = params.q?.trim() ?? '';
    if (!q) {
      return of(emptySearchResponse(q));
    }

    if (params.type === 'all') {
      return forkJoin({
        products: this.fetchProducts(params, q, 0, SEARCH_PREVIEW_SIZE),
        brands: this.fetchBrands(q, params.sort, 0, SEARCH_PREVIEW_SIZE),
        categories: this.fetchCategories(q, params.sort, 0, SEARCH_PREVIEW_SIZE),
        blogs: this.fetchBlogs(params, q, 0, SEARCH_PREVIEW_SIZE),
        buyingGuides: this.fetchBuyingGuides(params, q, 0, SEARCH_PREVIEW_SIZE),
        comparisons: this.fetchComparisons(params, q, 0, SEARCH_PREVIEW_SIZE),
      }).pipe(map((groups) => this.toResponse(q, groups)));
    }

    const empty = {
      products: of(null),
      brands: of(null),
      categories: of(null),
      blogs: of(null),
      buyingGuides: of(null),
      comparisons: of(null),
    };

    switch (params.type) {
      case 'products':
        return forkJoin({ ...empty, products: this.fetchProducts(params, q, params.page, params.size) }).pipe(
          map((groups) => this.toResponse(q, groups)),
        );
      case 'brands':
        return forkJoin({ ...empty, brands: this.fetchBrands(q, params.sort, params.page, params.size) }).pipe(
          map((groups) => this.toResponse(q, groups)),
        );
      case 'categories':
        return forkJoin({ ...empty, categories: this.fetchCategories(q, params.sort, params.page, params.size) }).pipe(
          map((groups) => this.toResponse(q, groups)),
        );
      case 'blogs':
        return forkJoin({ ...empty, blogs: this.fetchBlogs(params, q, params.page, params.size) }).pipe(
          map((groups) => this.toResponse(q, groups)),
        );
      case 'buying-guides':
        return forkJoin({ ...empty, buyingGuides: this.fetchBuyingGuides(params, q, params.page, params.size) }).pipe(
          map((groups) => this.toResponse(q, groups)),
        );
      case 'comparisons':
        return forkJoin({ ...empty, comparisons: this.fetchComparisons(params, q, params.page, params.size) }).pipe(
          map((groups) => this.toResponse(q, groups)),
        );
      default:
        return of(emptySearchResponse(q));
    }
  }

  suggest(term: string): Observable<SearchSuggestion[]> {
    const q = term.trim();
    if (q.length < MIN_SUGGESTION_LENGTH) {
      return of([]);
    }

    return forkJoin({
      products: this.productCatalogService.search({ search: q, page: 0, size: SUGGESTION_LIMIT_PRIMARY }).pipe(
        map((res) => res.content),
        catchError(() => of([] as Product[])),
      ),
      categories: this.categories$.pipe(
        map((all) => this.matchByName(all, q).slice(0, SUGGESTION_LIMIT_SECONDARY)),
        catchError(() => of([] as StoreCategorySummary[])),
      ),
      brands: this.brands$.pipe(
        map((all) => this.matchByName(all, q).slice(0, SUGGESTION_LIMIT_SECONDARY)),
        catchError(() => of([] as StoreBrandSummary[])),
      ),
      buyingGuides: this.buyingGuideService.list({ search: q, page: 0, size: SUGGESTION_LIMIT_SECONDARY }).pipe(
        map((res) => res.content),
        catchError(() => of([] as StoreBuyingGuideSummary[])),
      ),
      comparisons: this.comparisonService.list({ search: q, page: 0, size: SUGGESTION_LIMIT_SECONDARY }).pipe(
        map((res) => res.content),
        catchError(() => of([] as StoreComparisonSummary[])),
      ),
      blogs: this.blogService.list({ search: q, page: 0, size: SUGGESTION_LIMIT_SECONDARY }).pipe(
        map((res) => res.content),
        catchError(() => of([] as StoreBlogSummary[])),
      ),
    }).pipe(
      map(({ products, categories, brands, buyingGuides, comparisons, blogs }) => {
        const suggestions: SearchSuggestion[] = [
          ...products.map((p) => this.toProductSuggestion(p)),
          ...categories.map((c) => this.toCategorySuggestion(c)),
          ...brands.map((b) => this.toBrandSuggestion(b)),
          ...buyingGuides.map((g) => this.toBuyingGuideSuggestion(g)),
          ...comparisons.map((c) => this.toComparisonSuggestion(c)),
          ...blogs.map((b) => this.toBlogSuggestion(b)),
        ];
        return suggestions.slice(0, SUGGESTION_TOTAL_CAP);
      }),
    );
  }

  private fetchProducts(
    params: SearchQueryParams,
    q: string,
    page: number,
    size: number,
  ): Observable<SearchResultGroup<Product> | null> {
    return this.productCatalogService
      .search({
        search: q,
        category: params.category,
        brand: params.brand,
        minPrice: params.minPrice,
        maxPrice: params.maxPrice,
        rating: params.rating,
        availability: params.availability,
        discount: params.discount,
        sort: this.resolveSort(params.sort),
        page,
        size,
      })
      .pipe(
        map((res) => this.toGroup(res)),
        catchError(() => of(null)),
      );
  }

  private fetchBlogs(
    params: SearchQueryParams,
    q: string,
    page: number,
    size: number,
  ): Observable<SearchResultGroup<StoreBlogSummary> | null> {
    return this.blogService
      .list({ search: q, category: params.category, sort: this.resolveSort(params.sort), page, size })
      .pipe(
        map((res) => this.toGroup(res)),
        catchError(() => of(null)),
      );
  }

  private fetchComparisons(
    params: SearchQueryParams,
    q: string,
    page: number,
    size: number,
  ): Observable<SearchResultGroup<StoreComparisonSummary> | null> {
    return this.comparisonService
      .list({ search: q, category: params.category, brand: params.brand, sort: this.resolveSort(params.sort), page, size })
      .pipe(
        map((res) => this.toGroup(res)),
        catchError(() => of(null)),
      );
  }

  private fetchBuyingGuides(
    params: SearchQueryParams,
    q: string,
    page: number,
    size: number,
  ): Observable<SearchResultGroup<StoreBuyingGuideSummary> | null> {
    return this.buyingGuideService
      .list({ search: q, category: params.category, sort: this.resolveSort(params.sort), page, size })
      .pipe(
        map((res) => this.toGroup(res)),
        catchError(() => of(null)),
      );
  }

  private fetchBrands(
    q: string,
    sort: string,
    page: number,
    size: number,
  ): Observable<SearchResultGroup<StoreBrandSummary> | null> {
    return this.brands$.pipe(
      map((all) => this.paginateClient(this.sortLocal(this.matchByName(all, q), sort), page, size)),
      catchError(() => of(null)),
    );
  }

  private fetchCategories(
    q: string,
    sort: string,
    page: number,
    size: number,
  ): Observable<SearchResultGroup<StoreCategorySummary> | null> {
    return this.categories$.pipe(
      map((all) => this.paginateClient(this.sortLocal(this.matchByName(all, q), sort), page, size)),
      catchError(() => of(null)),
    );
  }

  /** 'relevance' is a UI-only sentinel — omit the param entirely so each backend applies its own default ordering. */
  private resolveSort(sort: string | undefined): string | undefined {
    return !sort || sort === 'relevance' ? undefined : sort;
  }

  private matchByName<T extends { name: string }>(items: T[], q: string): T[] {
    const term = q.toLowerCase();
    return items.filter((item) => item.name.toLowerCase().includes(term));
  }

  private sortLocal<T extends { name: string; productCount: number }>(items: T[], sort: string): T[] {
    switch (sort) {
      case 'az':
        return [...items].sort((a, b) => a.name.localeCompare(b.name));
      case 'za':
        return [...items].sort((a, b) => b.name.localeCompare(a.name));
      case 'popularity':
        return [...items].sort((a, b) => b.productCount - a.productCount);
      default:
        return items;
    }
  }

  private paginateClient<T>(items: T[], page: number, size: number): SearchResultGroup<T> {
    const start = page * size;
    return {
      items: items.slice(start, start + size),
      totalElements: items.length,
      totalPages: size > 0 ? Math.ceil(items.length / size) : 0,
      page,
      size,
    };
  }

  private toGroup<T>(res: PagedResponse<T>): SearchResultGroup<T> {
    return { items: res.content, totalElements: res.totalElements, totalPages: res.totalPages, page: res.number, size: res.size };
  }

  private toResponse(
    q: string,
    groups: {
      products: SearchResultGroup<Product> | null;
      brands: SearchResultGroup<StoreBrandSummary> | null;
      categories: SearchResultGroup<StoreCategorySummary> | null;
      blogs: SearchResultGroup<StoreBlogSummary> | null;
      buyingGuides: SearchResultGroup<StoreBuyingGuideSummary> | null;
      comparisons: SearchResultGroup<StoreComparisonSummary> | null;
    },
  ): SearchResponse {
    const totalResults = [groups.products, groups.brands, groups.categories, groups.blogs, groups.buyingGuides, groups.comparisons].reduce(
      (sum, g) => sum + (g?.totalElements ?? 0),
      0,
    );

    return { query: q, totalResults, ...groups };
  }

  private toProductSuggestion(product: Product): SearchSuggestion {
    return {
      type: 'PRODUCT',
      id: product.id,
      title: product.name,
      subtitle: product.brandName,
      imageUrl: product.imageUrl,
      routerLink: ['/product', product.slug],
    };
  }

  private toBrandSuggestion(brand: StoreBrandSummary): SearchSuggestion {
    return {
      type: 'BRAND',
      id: brand.id,
      title: brand.name,
      subtitle: `${brand.productCount} products`,
      imageUrl: brand.logoUrl,
      routerLink: ['/brand', brand.slug],
    };
  }

  private toCategorySuggestion(category: StoreCategorySummary): SearchSuggestion {
    return {
      type: 'CATEGORY',
      id: category.id,
      title: category.name,
      subtitle: `${category.productCount} products`,
      imageUrl: category.imageUrl,
      routerLink: ['/category', category.slug],
    };
  }

  private toBlogSuggestion(blog: StoreBlogSummary): SearchSuggestion {
    return {
      type: 'BLOG',
      id: blog.id,
      title: blog.title,
      subtitle: blog.categoryName,
      imageUrl: blog.featuredImageUrl,
      routerLink: ['/blog', blog.slug],
    };
  }

  private toBuyingGuideSuggestion(guide: StoreBuyingGuideSummary): SearchSuggestion {
    return {
      type: 'BUYING_GUIDE',
      id: guide.id,
      title: guide.title,
      subtitle: guide.categoryName,
      imageUrl: guide.featuredImageUrl,
      routerLink: ['/buying-guide', guide.slug],
    };
  }

  private toComparisonSuggestion(comparison: StoreComparisonSummary): SearchSuggestion {
    return {
      type: 'COMPARISON',
      id: comparison.id,
      title: comparison.title,
      subtitle: comparison.categoryName,
      imageUrl: comparison.featuredImageUrl,
      routerLink: ['/comparison', comparison.slug],
    };
  }
}

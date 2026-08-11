import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import { SeoManagedEntityType } from '../models/seo-metadata.model';
import { SeoEntityOption, SeoEntityOptionPage } from '../models/seo-entity-option.model';
import { CategoryService } from '../../category/services/category.service';
import { BrandService } from '../../brand/services/brand.service';
import { ProductService } from '../../product/services/product.service';
import { DEFAULT_PRODUCT_FILTER } from '../../product/models/product-filter.model';
import { DEFAULT_PRODUCT_SORT } from '../../product/models/product-sort.model';
import { BlogArticleService } from '../../blog/services/blog-article.service';
import { DEFAULT_BLOG_FILTER } from '../../blog/models/blog-filter.model';
import { DEFAULT_BLOG_SORT } from '../../blog/models/blog-sort.model';
import { BuyingGuideService } from '../../buying-guide/services/buying-guide.service';
import { DEFAULT_BUYING_GUIDE_FILTER } from '../../buying-guide/models/buying-guide-filter.model';
import { DEFAULT_BUYING_GUIDE_SORT } from '../../buying-guide/models/buying-guide-sort.model';
import { ComparisonService } from '../../comparison/services/comparison.service';
import { DEFAULT_COMPARISON_FILTER } from '../../comparison/models/comparison-filter.model';
import { DEFAULT_COMPARISON_SORT } from '../../comparison/models/comparison-sort.model';

const PAGE_SIZE_UNPAGINATED = 500;

/**
 * Adapter that lets the SEO module browse/search/look-up entities of any managed type without
 * duplicating each feature module's own list logic. The backend /seo endpoints only ever take an
 * (entityType, entityId) pair - there's no cross-entity search of their own - so this reuses each
 * module's real service. Category and Brand have no server-side keyword search or pagination
 * (their controllers just return the full list), so those two are filtered/paged client-side;
 * the other four already support server-side search.
 */
@Injectable({ providedIn: 'root' })
export class SeoEntityDirectoryService {
  constructor(
    private readonly categoryService: CategoryService,
    private readonly brandService: BrandService,
    private readonly productService: ProductService,
    private readonly blogArticleService: BlogArticleService,
    private readonly buyingGuideService: BuyingGuideService,
    private readonly comparisonService: ComparisonService,
  ) {}

  search(entityType: SeoManagedEntityType, keyword: string, page: number, size: number): Observable<SeoEntityOptionPage> {
    switch (entityType) {
      case 'CATEGORY':
        return this.searchClientSide(
          this.categoryService.getAll().pipe(map((items) => items.map((c) => ({ id: c.id, title: c.name, subtitle: c.slug })))),
          keyword,
          page,
          size,
        );
      case 'BRAND':
        return this.searchClientSide(
          this.brandService.getAll().pipe(map((items) => items.map((b) => ({ id: b.id, title: b.name, subtitle: b.slug })))),
          keyword,
          page,
          size,
        );
      case 'PRODUCT':
        return this.productService.search({ ...DEFAULT_PRODUCT_FILTER, keyword }, page, size, DEFAULT_PRODUCT_SORT).pipe(
          map((result) => ({
            content: result.content.map((p) => ({ id: p.id, title: p.name, subtitle: p.slug })),
            totalElements: result.totalElements,
            totalPages: result.totalPages,
          })),
        );
      case 'BLOG_ARTICLE':
        return this.blogArticleService.search({ ...DEFAULT_BLOG_FILTER, keyword }, page, size, DEFAULT_BLOG_SORT).pipe(
          map((result) => ({
            content: result.content.map((a) => ({ id: a.id, title: a.title, subtitle: a.slug })),
            totalElements: result.totalElements,
            totalPages: result.totalPages,
          })),
        );
      case 'BUYING_GUIDE':
        return this.buyingGuideService.search({ ...DEFAULT_BUYING_GUIDE_FILTER, keyword }, page, size, DEFAULT_BUYING_GUIDE_SORT).pipe(
          map((result) => ({
            content: result.content.map((g) => ({ id: g.id, title: g.title, subtitle: g.slug })),
            totalElements: result.totalElements,
            totalPages: result.totalPages,
          })),
        );
      case 'COMPARISON':
        return this.comparisonService.search({ ...DEFAULT_COMPARISON_FILTER, keyword }, page, size, DEFAULT_COMPARISON_SORT).pipe(
          map((result) => ({
            content: result.content.map((c) => ({ id: c.id, title: c.title, subtitle: c.slug })),
            totalElements: result.totalElements,
            totalPages: result.totalPages,
          })),
        );
    }
  }

  /** Resolves a single entity's display title/subtitle for the SEO editor header. */
  getOne(entityType: SeoManagedEntityType, entityId: string): Observable<SeoEntityOption> {
    switch (entityType) {
      case 'CATEGORY':
        return this.categoryService.getById(entityId).pipe(map((c) => ({ id: c.id, title: c.name, subtitle: c.slug })));
      case 'BRAND':
        return this.brandService.getById(entityId).pipe(map((b) => ({ id: b.id, title: b.name, subtitle: b.slug })));
      case 'PRODUCT':
        return this.productService.getById(entityId).pipe(map((p) => ({ id: p.id, title: p.name, subtitle: p.slug })));
      case 'BLOG_ARTICLE':
        return this.blogArticleService.getById(entityId).pipe(map((a) => ({ id: a.id, title: a.title, subtitle: a.slug })));
      case 'BUYING_GUIDE':
        return this.buyingGuideService.getById(entityId).pipe(map((g) => ({ id: g.id, title: g.title, subtitle: g.slug })));
      case 'COMPARISON':
        return this.comparisonService.getById(entityId).pipe(map((c) => ({ id: c.id, title: c.title, subtitle: c.slug })));
    }
  }

  private searchClientSide(options$: Observable<SeoEntityOption[]>, keyword: string, page: number, size: number): Observable<SeoEntityOptionPage> {
    return options$.pipe(
      map((options) => {
        const needle = keyword.trim().toLowerCase();
        const filtered = needle ? options.filter((o) => o.title.toLowerCase().includes(needle)) : options;
        const start = page * size;
        return {
          content: filtered.slice(start, start + Math.min(size, PAGE_SIZE_UNPAGINATED)),
          totalElements: filtered.length,
          totalPages: Math.max(1, Math.ceil(filtered.length / size)),
        };
      }),
    );
  }
}

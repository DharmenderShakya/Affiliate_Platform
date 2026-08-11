import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiConfigService } from '../../../core/services/api-config.service';
import { PagedResponse } from '../../../shared/models/paged-response.model';
import { Product } from '../../../shared/models/product.model';
import { StoreContentSummary } from '../../../shared/models/store-content-summary.model';
import { BlogCategorySummary } from '../models/blog-category-summary.model';
import { BlogSearchFilter } from '../models/blog-search-filter.model';
import { BlogTagSummary } from '../models/blog-tag-summary.model';
import { StoreBlogCategory } from '../models/store-blog-category.model';
import { StoreBlogDetail } from '../models/store-blog-detail.model';
import { StoreBlogSummary } from '../models/store-blog-summary.model';
import { StoreBlogTag } from '../models/store-blog-tag.model';

/** Talks to affiliate-api's /store/blogs surface - the single source of truth for the public Blog pages. */
@Injectable({
  providedIn: 'root',
})
export class BlogService {
  constructor(
    private readonly http: HttpClient,
    private readonly apiConfig: ApiConfigService,
  ) {}

  list(filter: BlogSearchFilter): Observable<PagedResponse<StoreBlogSummary>> {
    let params = new HttpParams().set('page', filter.page).set('size', filter.size);
    if (filter.search) {
      params = params.set('search', filter.search);
    }
    if (filter.category) {
      params = params.set('category', filter.category);
    }
    if (filter.tag) {
      params = params.set('tag', filter.tag);
    }
    if (filter.sort) {
      params = params.set('sort', filter.sort);
    }
    return this.http.get<PagedResponse<StoreBlogSummary>>(this.apiConfig.buildUrl('storeBlogs'), { params });
  }

  getCategories(): Observable<BlogCategorySummary[]> {
    return this.http.get<BlogCategorySummary[]>(this.apiConfig.buildUrl('storeBlogs', 'categories'));
  }

  getTags(): Observable<BlogTagSummary[]> {
    return this.http.get<BlogTagSummary[]>(this.apiConfig.buildUrl('storeBlogs', 'tags'));
  }

  getByCategory(categorySlug: string, page: number, size: number): Observable<StoreBlogCategory> {
    const params = new HttpParams().set('page', page).set('size', size);
    return this.http.get<StoreBlogCategory>(this.apiConfig.buildUrl('storeBlogs', 'category', categorySlug), { params });
  }

  getByTag(tagSlug: string, page: number, size: number): Observable<StoreBlogTag> {
    const params = new HttpParams().set('page', page).set('size', size);
    return this.http.get<StoreBlogTag>(this.apiConfig.buildUrl('storeBlogs', 'tag', tagSlug), { params });
  }

  getDetail(slug: string): Observable<StoreBlogDetail> {
    return this.http.get<StoreBlogDetail>(this.apiConfig.buildUrl('storeBlogs', slug));
  }

  getRelated(slug: string, limit = 5): Observable<StoreBlogSummary[]> {
    const params = new HttpParams().set('limit', limit);
    return this.http.get<StoreBlogSummary[]>(this.apiConfig.buildUrl('storeBlogs', slug, 'related'), { params });
  }

  getProducts(slug: string, limit = 4): Observable<Product[]> {
    const params = new HttpParams().set('limit', limit);
    return this.http.get<Product[]>(this.apiConfig.buildUrl('storeBlogs', slug, 'products'), { params });
  }

  getBuyingGuides(slug: string, limit = 4): Observable<StoreContentSummary[]> {
    const params = new HttpParams().set('limit', limit);
    return this.http.get<StoreContentSummary[]>(this.apiConfig.buildUrl('storeBlogs', slug, 'buying-guides'), { params });
  }

  getComparisons(slug: string, limit = 4): Observable<StoreContentSummary[]> {
    const params = new HttpParams().set('limit', limit);
    return this.http.get<StoreContentSummary[]>(this.apiConfig.buildUrl('storeBlogs', slug, 'comparisons'), { params });
  }
}

import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiConfigService } from '../../../core/services/api-config.service';
import { FaqItem } from '../../../shared/models/faq-item.model';
import { PagedResponse } from '../../../shared/models/paged-response.model';
import { Product } from '../../../shared/models/product.model';
import { ReviewItem } from '../../../shared/models/review-item.model';
import { StoreContentSummary } from '../../../shared/models/store-content-summary.model';
import { StoreBrandDetail } from '../models/store-brand-detail.model';

export interface BrandProductQuery {
  search?: string;
  sort?: string;
  page: number;
  size: number;
}

@Injectable({
  providedIn: 'root',
})
export class BrandDetailService {
  constructor(
    private readonly http: HttpClient,
    private readonly apiConfig: ApiConfigService,
  ) {}

  getDetail(slug: string): Observable<StoreBrandDetail> {
    return this.http.get<StoreBrandDetail>(this.apiConfig.buildUrl('storeBrands', slug));
  }

  getProducts(slug: string, query: BrandProductQuery): Observable<PagedResponse<Product>> {
    let params = new HttpParams().set('page', query.page).set('size', query.size);
    if (query.search) {
      params = params.set('search', query.search);
    }
    if (query.sort) {
      params = params.set('sort', query.sort);
    }
    return this.http.get<PagedResponse<Product>>(this.apiConfig.buildUrl('storeBrands', slug, 'products'), { params });
  }

  getReviews(slug: string, page: number, size: number): Observable<PagedResponse<ReviewItem>> {
    const params = new HttpParams().set('page', page).set('size', size);
    return this.http.get<PagedResponse<ReviewItem>>(this.apiConfig.buildUrl('storeBrands', slug, 'reviews'), { params });
  }

  getFaqs(slug: string): Observable<FaqItem[]> {
    return this.http.get<FaqItem[]>(this.apiConfig.buildUrl('storeBrands', slug, 'faqs'));
  }

  getBuyingGuides(slug: string): Observable<StoreContentSummary[]> {
    return this.http.get<StoreContentSummary[]>(this.apiConfig.buildUrl('storeBrands', slug, 'buying-guides'));
  }

  getComparisons(slug: string): Observable<StoreContentSummary[]> {
    return this.http.get<StoreContentSummary[]>(this.apiConfig.buildUrl('storeBrands', slug, 'comparisons'));
  }

  getBlogs(slug: string): Observable<StoreContentSummary[]> {
    return this.http.get<StoreContentSummary[]>(this.apiConfig.buildUrl('storeBrands', slug, 'blogs'));
  }
}

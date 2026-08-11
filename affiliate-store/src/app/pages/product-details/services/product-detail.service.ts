import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiConfigService } from '../../../core/services/api-config.service';
import { FaqItem } from '../../../shared/models/faq-item.model';
import { PagedResponse } from '../../../shared/models/paged-response.model';
import { Product } from '../../../shared/models/product.model';
import { ReviewItem } from '../../../shared/models/review-item.model';
import { StoreContentSummary } from '../../../shared/models/store-content-summary.model';
import { StoreProductDetail } from '../models/store-product-detail.model';

@Injectable({
  providedIn: 'root',
})
export class ProductDetailService {
  constructor(
    private readonly http: HttpClient,
    private readonly apiConfig: ApiConfigService,
  ) {}

  getDetail(slug: string): Observable<StoreProductDetail> {
    return this.http.get<StoreProductDetail>(this.apiConfig.buildUrl('storeProducts', slug));
  }

  getReviews(slug: string, page: number, size: number): Observable<PagedResponse<ReviewItem>> {
    const params = new HttpParams().set('page', page).set('size', size);
    return this.http.get<PagedResponse<ReviewItem>>(this.apiConfig.buildUrl('storeProducts', slug, 'reviews'), { params });
  }

  getFaqs(slug: string): Observable<FaqItem[]> {
    return this.http.get<FaqItem[]>(this.apiConfig.buildUrl('storeProducts', slug, 'faqs'));
  }

  getRelated(slug: string): Observable<Product[]> {
    return this.http.get<Product[]>(this.apiConfig.buildUrl('storeProducts', slug, 'related'));
  }

  getBuyingGuides(slug: string): Observable<StoreContentSummary[]> {
    return this.http.get<StoreContentSummary[]>(this.apiConfig.buildUrl('storeProducts', slug, 'buying-guides'));
  }

  getComparisons(slug: string): Observable<StoreContentSummary[]> {
    return this.http.get<StoreContentSummary[]>(this.apiConfig.buildUrl('storeProducts', slug, 'comparisons'));
  }
}

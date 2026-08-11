import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiConfigService } from '../../../core/services/api-config.service';
import { PagedResponse } from '../../../shared/models/paged-response.model';
import { StoreContentSummary } from '../../../shared/models/store-content-summary.model';
import { ComparisonProductView } from '../models/comparison-product-view.model';
import { ComparisonSearchFilter } from '../models/comparison-search-filter.model';
import { StoreComparisonDetail } from '../models/store-comparison-detail.model';
import { StoreComparisonSummary } from '../models/store-comparison-summary.model';

/** Talks to affiliate-api's /store/comparisons surface - the single source of truth for the public Comparison pages. */
@Injectable({
  providedIn: 'root',
})
export class ComparisonService {
  constructor(
    private readonly http: HttpClient,
    private readonly apiConfig: ApiConfigService,
  ) {}

  list(filter: ComparisonSearchFilter): Observable<PagedResponse<StoreComparisonSummary>> {
    let params = new HttpParams().set('page', filter.page).set('size', filter.size);
    if (filter.search) {
      params = params.set('search', filter.search);
    }
    if (filter.category) {
      params = params.set('category', filter.category);
    }
    if (filter.brand) {
      params = params.set('brand', filter.brand);
    }
    if (filter.sort) {
      params = params.set('sort', filter.sort);
    }
    return this.http.get<PagedResponse<StoreComparisonSummary>>(this.apiConfig.buildUrl('storeComparisons'), { params });
  }

  getDetail(slug: string): Observable<StoreComparisonDetail> {
    return this.http.get<StoreComparisonDetail>(this.apiConfig.buildUrl('storeComparisons', slug));
  }

  getProducts(slug: string): Observable<ComparisonProductView[]> {
    return this.http.get<ComparisonProductView[]>(this.apiConfig.buildUrl('storeComparisons', slug, 'products'));
  }

  getRelated(slug: string, limit = 5): Observable<StoreComparisonSummary[]> {
    const params = new HttpParams().set('limit', limit);
    return this.http.get<StoreComparisonSummary[]>(this.apiConfig.buildUrl('storeComparisons', slug, 'related'), { params });
  }

  getBuyingGuides(slug: string, limit = 4): Observable<StoreContentSummary[]> {
    const params = new HttpParams().set('limit', limit);
    return this.http.get<StoreContentSummary[]>(this.apiConfig.buildUrl('storeComparisons', slug, 'buying-guides'), { params });
  }

  getBlogs(slug: string, limit = 4): Observable<StoreContentSummary[]> {
    const params = new HttpParams().set('limit', limit);
    return this.http.get<StoreContentSummary[]>(this.apiConfig.buildUrl('storeComparisons', slug, 'blogs'), { params });
  }
}

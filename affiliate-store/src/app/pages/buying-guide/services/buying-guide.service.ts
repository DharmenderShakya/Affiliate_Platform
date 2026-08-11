import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiConfigService } from '../../../core/services/api-config.service';
import { PagedResponse } from '../../../shared/models/paged-response.model';
import { StoreContentSummary } from '../../../shared/models/store-content-summary.model';
import { BuyingGuideProductView } from '../models/buying-guide-product-view.model';
import { BuyingGuideSearchFilter } from '../models/buying-guide-search-filter.model';
import { StoreBuyingGuideDetail } from '../models/store-buying-guide-detail.model';
import { StoreBuyingGuideSummary } from '../models/store-buying-guide-summary.model';

/** Talks to affiliate-api's /store/buying-guides surface - the single source of truth for the public Buying Guide pages. */
@Injectable({
  providedIn: 'root',
})
export class BuyingGuideService {
  constructor(
    private readonly http: HttpClient,
    private readonly apiConfig: ApiConfigService,
  ) {}

  list(filter: BuyingGuideSearchFilter): Observable<PagedResponse<StoreBuyingGuideSummary>> {
    let params = new HttpParams().set('page', filter.page).set('size', filter.size);
    if (filter.search) {
      params = params.set('search', filter.search);
    }
    if (filter.category) {
      params = params.set('category', filter.category);
    }
    if (filter.sort) {
      params = params.set('sort', filter.sort);
    }
    return this.http.get<PagedResponse<StoreBuyingGuideSummary>>(this.apiConfig.buildUrl('storeBuyingGuides'), { params });
  }

  getDetail(slug: string): Observable<StoreBuyingGuideDetail> {
    return this.http.get<StoreBuyingGuideDetail>(this.apiConfig.buildUrl('storeBuyingGuides', slug));
  }

  getProducts(slug: string): Observable<BuyingGuideProductView[]> {
    return this.http.get<BuyingGuideProductView[]>(this.apiConfig.buildUrl('storeBuyingGuides', slug, 'products'));
  }

  getRelated(slug: string, limit = 5): Observable<StoreBuyingGuideSummary[]> {
    const params = new HttpParams().set('limit', limit);
    return this.http.get<StoreBuyingGuideSummary[]>(this.apiConfig.buildUrl('storeBuyingGuides', slug, 'related'), { params });
  }

  getComparisons(slug: string, limit = 4): Observable<StoreContentSummary[]> {
    const params = new HttpParams().set('limit', limit);
    return this.http.get<StoreContentSummary[]>(this.apiConfig.buildUrl('storeBuyingGuides', slug, 'comparisons'), { params });
  }

  getBlogs(slug: string, limit = 4): Observable<StoreContentSummary[]> {
    const params = new HttpParams().set('limit', limit);
    return this.http.get<StoreContentSummary[]>(this.apiConfig.buildUrl('storeBuyingGuides', slug, 'blogs'), { params });
  }
}

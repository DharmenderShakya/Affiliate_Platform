import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../../environments/environment';
import { PaginatedResponse } from '../../../core/models/paginated-response.model';
import {
  BuyingGuideProductRankingRequest,
  BuyingGuideProductRequest,
  BuyingGuideRequest,
  BuyingGuideSchedulePublicationRequest,
  BuyingGuideSectionRequest,
} from '../models/buying-guide-request.model';
import { BuyingGuideResponse } from '../models/buying-guide-response.model';
import { BuyingGuideFilter } from '../models/buying-guide-filter.model';
import { BuyingGuideSort } from '../models/buying-guide-sort.model';
import { BuyingGuideSchemaOrgArticle } from '../models/buying-guide-seo.model';

@Injectable({ providedIn: 'root' })
export class BuyingGuideService {
  private readonly baseUrl = `${environment.apiBaseUrl}/buying-guides`;

  constructor(private readonly http: HttpClient) {}

  search(
    filter: BuyingGuideFilter,
    page: number,
    size: number,
    sort: BuyingGuideSort,
  ): Observable<PaginatedResponse<BuyingGuideResponse>> {
    return this.http.get<PaginatedResponse<BuyingGuideResponse>>(this.baseUrl, {
      params: this.buildParams(filter, page, size, sort),
    });
  }

  getById(id: string): Observable<BuyingGuideResponse> {
    return this.http.get<BuyingGuideResponse>(`${this.baseUrl}/${id}`);
  }

  create(request: BuyingGuideRequest): Observable<BuyingGuideResponse> {
    return this.http.post<BuyingGuideResponse>(this.baseUrl, request);
  }

  update(id: string, request: BuyingGuideRequest): Observable<BuyingGuideResponse> {
    return this.http.put<BuyingGuideResponse>(`${this.baseUrl}/${id}`, request);
  }

  delete(id: string): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }

  /** Forces status back to DRAFT regardless of current status - the only way to "unpublish". */
  saveDraft(id: string, request: BuyingGuideRequest): Observable<BuyingGuideResponse> {
    return this.http.put<BuyingGuideResponse>(`${this.baseUrl}/${id}/draft`, request);
  }

  submitForReview(id: string): Observable<BuyingGuideResponse> {
    return this.http.patch<BuyingGuideResponse>(`${this.baseUrl}/${id}/submit-for-review`, {});
  }

  publish(id: string): Observable<BuyingGuideResponse> {
    return this.http.patch<BuyingGuideResponse>(`${this.baseUrl}/${id}/publish`, {});
  }

  schedulePublication(id: string, request: BuyingGuideSchedulePublicationRequest): Observable<BuyingGuideResponse> {
    return this.http.patch<BuyingGuideResponse>(`${this.baseUrl}/${id}/schedule`, request);
  }

  addProduct(guideId: string, request: BuyingGuideProductRequest): Observable<BuyingGuideResponse> {
    return this.http.post<BuyingGuideResponse>(`${this.baseUrl}/${guideId}/products`, request);
  }

  updateProduct(guideId: string, itemId: string, request: BuyingGuideProductRequest): Observable<BuyingGuideResponse> {
    return this.http.put<BuyingGuideResponse>(`${this.baseUrl}/${guideId}/products/${itemId}`, request);
  }

  removeProduct(guideId: string, itemId: string): Observable<BuyingGuideResponse> {
    return this.http.delete<BuyingGuideResponse>(`${this.baseUrl}/${guideId}/products/${itemId}`);
  }

  reorderProducts(guideId: string, request: BuyingGuideProductRankingRequest): Observable<BuyingGuideResponse> {
    return this.http.put<BuyingGuideResponse>(`${this.baseUrl}/${guideId}/products/order`, request);
  }

  addSection(guideId: string, request: BuyingGuideSectionRequest): Observable<BuyingGuideResponse> {
    return this.http.post<BuyingGuideResponse>(`${this.baseUrl}/${guideId}/sections`, request);
  }

  updateSection(guideId: string, sectionId: string, request: BuyingGuideSectionRequest): Observable<BuyingGuideResponse> {
    return this.http.put<BuyingGuideResponse>(`${this.baseUrl}/${guideId}/sections/${sectionId}`, request);
  }

  removeSection(guideId: string, sectionId: string): Observable<BuyingGuideResponse> {
    return this.http.delete<BuyingGuideResponse>(`${this.baseUrl}/${guideId}/sections/${sectionId}`);
  }

  /** Deterministic Schema.org Article JSON-LD, built server-side from the guide's own fields. */
  getSchema(id: string): Observable<BuyingGuideSchemaOrgArticle> {
    return this.http.get<BuyingGuideSchemaOrgArticle>(`${this.baseUrl}/${id}/schema`);
  }

  private buildParams(filter: BuyingGuideFilter, page: number, size: number, sort: BuyingGuideSort): HttpParams {
    let params = new HttpParams()
      .set('page', page)
      .set('size', size)
      .set('sort', `${sort.field},${sort.direction}`);

    if (filter.keyword.trim()) {
      params = params.set('keyword', filter.keyword.trim());
    }
    if (filter.categoryId !== 'all') {
      params = params.set('categoryId', filter.categoryId);
    }
    if (filter.tagId !== 'all') {
      params = params.set('tagId', filter.tagId);
    }
    if (filter.status !== 'all') {
      params = params.set('status', filter.status);
    }
    if (filter.featured !== 'all') {
      params = params.set('featured', filter.featured === 'featured');
    }
    if (filter.aiGenerated !== 'all') {
      params = params.set('aiGenerated', filter.aiGenerated === 'ai-generated');
    }

    return params;
  }
}

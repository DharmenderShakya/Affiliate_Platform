import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../../environments/environment';
import { PaginatedResponse } from '../../../core/models/paginated-response.model';
import {
  ComparisonProductRequest,
  ComparisonRequest,
  ComparisonSchedulePublicationRequest,
} from '../models/comparison-request.model';
import { ComparisonResponse } from '../models/comparison-response.model';
import { ComparisonFilter } from '../models/comparison-filter.model';
import { ComparisonSort } from '../models/comparison-sort.model';
import { ComparisonWinner } from '../models/comparison-winner.model';
import { SchemaOrgComparisonResponse } from '../models/comparison-schema.model';

@Injectable({ providedIn: 'root' })
export class ComparisonService {
  private readonly baseUrl = `${environment.apiBaseUrl}/comparisons`;

  constructor(private readonly http: HttpClient) {}

  search(
    filter: ComparisonFilter,
    page: number,
    size: number,
    sort: ComparisonSort,
  ): Observable<PaginatedResponse<ComparisonResponse>> {
    return this.http.get<PaginatedResponse<ComparisonResponse>>(this.baseUrl, {
      params: this.buildParams(filter, page, size, sort),
    });
  }

  getById(id: string): Observable<ComparisonResponse> {
    return this.http.get<ComparisonResponse>(`${this.baseUrl}/${id}`);
  }

  getBySlug(slug: string): Observable<ComparisonResponse> {
    return this.http.get<ComparisonResponse>(`${this.baseUrl}/slug/${slug}`);
  }

  create(request: ComparisonRequest): Observable<ComparisonResponse> {
    return this.http.post<ComparisonResponse>(this.baseUrl, request);
  }

  update(id: string, request: ComparisonRequest): Observable<ComparisonResponse> {
    return this.http.put<ComparisonResponse>(`${this.baseUrl}/${id}`, request);
  }

  delete(id: string): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }

  /** Forces status back to DRAFT regardless of current status - the only way to "unpublish". */
  saveDraft(id: string, request: ComparisonRequest): Observable<ComparisonResponse> {
    return this.http.put<ComparisonResponse>(`${this.baseUrl}/${id}/draft`, request);
  }

  submitForReview(id: string): Observable<ComparisonResponse> {
    return this.http.patch<ComparisonResponse>(`${this.baseUrl}/${id}/submit-for-review`, {});
  }

  publish(id: string): Observable<ComparisonResponse> {
    return this.http.patch<ComparisonResponse>(`${this.baseUrl}/${id}/publish`, {});
  }

  schedulePublication(id: string, request: ComparisonSchedulePublicationRequest): Observable<ComparisonResponse> {
    return this.http.patch<ComparisonResponse>(`${this.baseUrl}/${id}/schedule`, request);
  }

  addProduct(comparisonId: string, request: ComparisonProductRequest): Observable<ComparisonResponse> {
    return this.http.post<ComparisonResponse>(`${this.baseUrl}/${comparisonId}/products`, request);
  }

  updateProduct(comparisonId: string, itemId: string, request: ComparisonProductRequest): Observable<ComparisonResponse> {
    return this.http.put<ComparisonResponse>(`${this.baseUrl}/${comparisonId}/products/${itemId}`, request);
  }

  removeProduct(comparisonId: string, itemId: string): Observable<ComparisonResponse> {
    return this.http.delete<ComparisonResponse>(`${this.baseUrl}/${comparisonId}/products/${itemId}`);
  }

  /**
   * Rebuilds the comparison table (attribute rows) from scratch out of each compared product's
   * current specifications/attributes. Safe to call repeatedly - deterministic, not AI-generated.
   */
  generateComparisonTable(id: string): Observable<ComparisonResponse> {
    return this.http.post<ComparisonResponse>(`${this.baseUrl}/${id}/generate-table`, {});
  }

  /** Algorithmic winner recommendation with a plain-language reason - not user-selectable. */
  getWinnerRecommendation(id: string): Observable<ComparisonWinner> {
    return this.http.get<ComparisonWinner>(`${this.baseUrl}/${id}/winner`);
  }

  /** Deterministic Schema.org ItemList JSON-LD, built server-side from the comparison's own fields. */
  getSchema(id: string): Observable<SchemaOrgComparisonResponse> {
    return this.http.get<SchemaOrgComparisonResponse>(`${this.baseUrl}/${id}/schema`);
  }

  getRelated(id: string, limit = 5): Observable<ComparisonResponse[]> {
    return this.http.get<ComparisonResponse[]>(`${this.baseUrl}/${id}/related`, {
      params: new HttpParams().set('limit', limit),
    });
  }

  recordView(id: string): Observable<void> {
    return this.http.post<void>(`${this.baseUrl}/${id}/view`, {});
  }

  private buildParams(filter: ComparisonFilter, page: number, size: number, sort: ComparisonSort): HttpParams {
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

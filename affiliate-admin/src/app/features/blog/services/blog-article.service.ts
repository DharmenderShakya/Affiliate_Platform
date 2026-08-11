import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../../environments/environment';
import { PaginatedResponse } from '../../../core/models/paginated-response.model';
import { BlogArticleRequest } from '../models/blog-article-request.model';
import { BlogArticleResponse } from '../models/blog-article-response.model';
import { BlogSchedulePublicationRequest } from '../models/blog-schedule-request.model';
import { BlogTagSummary } from '../models/blog-tag-summary.model';
import { BlogFilter } from '../models/blog-filter.model';
import { BlogSort } from '../models/blog-sort.model';

@Injectable({ providedIn: 'root' })
export class BlogArticleService {
  private readonly baseUrl = `${environment.apiBaseUrl}/blog-articles`;

  constructor(private readonly http: HttpClient) {}

  search(
    filter: BlogFilter,
    page: number,
    size: number,
    sort: BlogSort,
  ): Observable<PaginatedResponse<BlogArticleResponse>> {
    return this.http.get<PaginatedResponse<BlogArticleResponse>>(this.baseUrl, {
      params: this.buildParams(filter, page, size, sort),
    });
  }

  getById(id: string): Observable<BlogArticleResponse> {
    return this.http.get<BlogArticleResponse>(`${this.baseUrl}/${id}`);
  }

  create(request: BlogArticleRequest): Observable<BlogArticleResponse> {
    return this.http.post<BlogArticleResponse>(this.baseUrl, request);
  }

  update(id: string, request: BlogArticleRequest): Observable<BlogArticleResponse> {
    return this.http.put<BlogArticleResponse>(`${this.baseUrl}/${id}`, request);
  }

  delete(id: string): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }

  /** Forces status back to DRAFT regardless of current status - the only way to "unpublish". */
  saveDraft(id: string, request: BlogArticleRequest): Observable<BlogArticleResponse> {
    return this.http.put<BlogArticleResponse>(`${this.baseUrl}/${id}/draft`, request);
  }

  submitForReview(id: string): Observable<BlogArticleResponse> {
    return this.http.patch<BlogArticleResponse>(`${this.baseUrl}/${id}/submit-for-review`, {});
  }

  publish(id: string): Observable<BlogArticleResponse> {
    return this.http.patch<BlogArticleResponse>(`${this.baseUrl}/${id}/publish`, {});
  }

  schedulePublication(id: string, request: BlogSchedulePublicationRequest): Observable<BlogArticleResponse> {
    return this.http.patch<BlogArticleResponse>(`${this.baseUrl}/${id}/schedule`, request);
  }

  /** Best-effort tag source - see BlogTagSummary doc: usage summary, not a full tag catalog. */
  getTags(): Observable<BlogTagSummary[]> {
    return this.http.get<BlogTagSummary[]>(`${this.baseUrl}/tags`);
  }

  private buildParams(filter: BlogFilter, page: number, size: number, sort: BlogSort): HttpParams {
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

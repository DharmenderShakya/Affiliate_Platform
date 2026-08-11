import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../../environments/environment';
import { PaginatedResponse } from '../../../core/models/paginated-response.model';
import { AiGenerationRequest } from '../models/ai-generation-request.model';
import { AiPromptRequest, GenerateableContentType } from '../models/ai-generate-request.model';
import { AiHistoryFilter } from '../models/ai-history-filter.model';
import { AiUsageStatistics } from '../models/ai-usage-statistics.model';
import { TokenUsageReport, TokenUsageReportFilter } from '../models/ai-token-usage-report.model';
import { AiProvider, AiProviderHealthCheck } from '../models/ai-provider.model';

/** <input type="date"> yields a bare 'YYYY-MM-DD' string - widen it to a full ISO instant the backend's @DateTimeFormat(ISO.DATE_TIME) can parse. */
function startOfDayInstant(date: string): string {
  return `${date}T00:00:00Z`;
}

function endOfDayInstant(date: string): string {
  return `${date}T23:59:59Z`;
}

const GENERATE_PATH: Record<GenerateableContentType, string> = {
  BLOG_ARTICLE: 'generate-blog-article',
  PRODUCT_REVIEW: 'generate-review',
  PRODUCT_DESCRIPTION: 'generate-description',
  BUYING_GUIDE: 'generate-buying-guide',
  COMPARISON: 'generate-comparison',
  SEO_META: 'generate-seo',
};

/**
 * Client for the /ai endpoints. A generation failure (upstream provider error) is never an HTTP
 * error - every generate-* call returns 200 with status FAILED and an errorMessage. There is no
 * create/update/delete endpoint for providers; they're only listed and health-checked here.
 */
@Injectable({ providedIn: 'root' })
export class AiService {
  private readonly baseUrl = `${environment.apiBaseUrl}/ai`;

  constructor(private readonly http: HttpClient) {}

  generate(contentType: GenerateableContentType, request: AiPromptRequest): Observable<AiGenerationRequest> {
    return this.http.post<AiGenerationRequest>(`${this.baseUrl}/${GENERATE_PATH[contentType]}`, request);
  }

  getHistory(filter: AiHistoryFilter, page: number, size: number): Observable<PaginatedResponse<AiGenerationRequest>> {
    let params = new HttpParams().set('page', page).set('size', size);
    if (filter.status !== 'all') {
      params = params.set('status', filter.status);
    }
    if (filter.contentType !== 'all') {
      params = params.set('contentType', filter.contentType);
    }
    if (filter.providerId !== 'all') {
      params = params.set('providerId', filter.providerId);
    }
    if (filter.startDate) {
      params = params.set('startDate', startOfDayInstant(filter.startDate));
    }
    if (filter.endDate) {
      params = params.set('endDate', endOfDayInstant(filter.endDate));
    }
    return this.http.get<PaginatedResponse<AiGenerationRequest>>(`${this.baseUrl}/history`, { params });
  }

  getStatistics(): Observable<AiUsageStatistics> {
    return this.http.get<AiUsageStatistics>(`${this.baseUrl}/statistics`);
  }

  getTokenUsageReport(filter: TokenUsageReportFilter): Observable<TokenUsageReport> {
    let params = new HttpParams();
    if (filter.startDate) {
      params = params.set('startDate', startOfDayInstant(filter.startDate));
    }
    if (filter.endDate) {
      params = params.set('endDate', endOfDayInstant(filter.endDate));
    }
    if (filter.providerId !== 'all') {
      params = params.set('providerId', filter.providerId);
    }
    if (filter.contentType !== 'all') {
      params = params.set('contentType', filter.contentType);
    }
    return this.http.get<TokenUsageReport>(`${this.baseUrl}/reports/token-usage`, { params });
  }

  getErrorLogs(page: number, size: number): Observable<PaginatedResponse<AiGenerationRequest>> {
    return this.http.get<PaginatedResponse<AiGenerationRequest>>(`${this.baseUrl}/error-logs`, {
      params: new HttpParams().set('page', page).set('size', size),
    });
  }

  getRetryQueue(page: number, size: number): Observable<PaginatedResponse<AiGenerationRequest>> {
    return this.http.get<PaginatedResponse<AiGenerationRequest>>(`${this.baseUrl}/retry-queue`, {
      params: new HttpParams().set('page', page).set('size', size),
    });
  }

  retry(id: string): Observable<AiGenerationRequest> {
    return this.http.post<AiGenerationRequest>(`${this.baseUrl}/retry-queue/${id}/retry`, {});
  }

  getProviders(): Observable<AiProvider[]> {
    return this.http.get<AiProvider[]>(`${this.baseUrl}/providers`);
  }

  checkAllProvidersHealth(): Observable<AiProviderHealthCheck[]> {
    return this.http.get<AiProviderHealthCheck[]>(`${this.baseUrl}/providers/health`);
  }

  checkProviderHealth(id: string): Observable<AiProviderHealthCheck> {
    return this.http.get<AiProviderHealthCheck>(`${this.baseUrl}/providers/${id}/health`);
  }
}

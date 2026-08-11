import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../../environments/environment';
import { ComparisonSeoMetadata, ComparisonSeoMetadataRequest } from '../models/comparison-seo.model';

/**
 * Thin client for the shared /seo endpoints, scoped to COMPARISON entities.
 * SEO metadata is a generic, entity-agnostic record on the backend; this client only
 * covers what the Comparison SEO tab needs: read/create/update the one record linked
 * to a given comparison.
 */
@Injectable({ providedIn: 'root' })
export class ComparisonSeoService {
  private readonly baseUrl = `${environment.apiBaseUrl}/seo`;

  constructor(private readonly http: HttpClient) {}

  getByComparisonId(comparisonId: string): Observable<ComparisonSeoMetadata> {
    return this.http.get<ComparisonSeoMetadata>(`${this.baseUrl}/entity/COMPARISON/${comparisonId}`);
  }

  create(request: ComparisonSeoMetadataRequest): Observable<ComparisonSeoMetadata> {
    return this.http.post<ComparisonSeoMetadata>(this.baseUrl, request);
  }

  update(id: string, request: ComparisonSeoMetadataRequest): Observable<ComparisonSeoMetadata> {
    return this.http.put<ComparisonSeoMetadata>(`${this.baseUrl}/${id}`, request);
  }
}

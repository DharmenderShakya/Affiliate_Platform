import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../../environments/environment';
import { SeoEntityType, SeoMetadata } from '../models/seo-metadata.model';
import { SeoMetadataRequest } from '../models/seo-metadata-request.model';
import { SeoScore } from '../models/seo-score.model';
import { SeoValidationResult } from '../models/seo-validation.model';
import { SeoAiGeneration } from '../models/seo-ai-suggestion.model';

/**
 * Client for the generic /seo endpoints. Deliberately does NOT expose a list/search or delete
 * call - the backend's SeoController has neither (metadata records are only reachable by id or
 * by (entityType, entityId)), nor does it expose sitemap-entry/robots-rule CRUD, schema/OG/
 * Twitter-tag generation, breadcrumbs, or duplicate-content detection - those SeoService methods
 * exist on the backend but aren't wired to any controller endpoint yet.
 */
@Injectable({ providedIn: 'root' })
export class SeoService {
  private readonly baseUrl = `${environment.apiBaseUrl}/seo`;

  constructor(private readonly http: HttpClient) {}

  getById(id: string): Observable<SeoMetadata> {
    return this.http.get<SeoMetadata>(`${this.baseUrl}/${id}`);
  }

  getByEntity(entityType: SeoEntityType, entityId: string): Observable<SeoMetadata> {
    return this.http.get<SeoMetadata>(`${this.baseUrl}/entity/${entityType}/${entityId}`);
  }

  create(request: SeoMetadataRequest): Observable<SeoMetadata> {
    return this.http.post<SeoMetadata>(this.baseUrl, request);
  }

  update(id: string, request: SeoMetadataRequest): Observable<SeoMetadata> {
    return this.http.put<SeoMetadata>(`${this.baseUrl}/${id}`, request);
  }

  generateAiSeo(entityType: SeoEntityType, entityId: string, aiProviderId?: string): Observable<SeoAiGeneration> {
    return this.http.post<SeoAiGeneration>(`${this.baseUrl}/entity/${entityType}/${entityId}/generate-ai`, {
      aiProviderId: aiProviderId ?? null,
    });
  }

  getScore(metadataId: string): Observable<SeoScore> {
    return this.http.get<SeoScore>(`${this.baseUrl}/${metadataId}/score`);
  }

  validate(request: SeoMetadataRequest): Observable<SeoValidationResult> {
    return this.http.post<SeoValidationResult>(`${this.baseUrl}/validate`, request);
  }

  isDuplicate(entityType?: SeoEntityType, entityId?: string, urlPath?: string, excludingId?: string): Observable<boolean> {
    let params = new HttpParams();
    if (entityType) {
      params = params.set('entityType', entityType);
    }
    if (entityId) {
      params = params.set('entityId', entityId);
    }
    if (urlPath) {
      params = params.set('urlPath', urlPath);
    }
    if (excludingId) {
      params = params.set('excludingId', excludingId);
    }
    return this.http.get<boolean>(`${this.baseUrl}/duplicate`, { params });
  }

  /** Plain-text response (no JSON envelope) - must use responseType: 'text' or Angular tries to JSON-parse it. */
  generateSlug(entityType: SeoEntityType, entityId?: string, title?: string): Observable<string> {
    let params = new HttpParams().set('entityType', entityType);
    if (entityId) {
      params = params.set('entityId', entityId);
    }
    if (title) {
      params = params.set('title', title);
    }
    return this.http.get(`${this.baseUrl}/slug`, { params, responseType: 'text' });
  }

  generateCanonicalUrl(urlPath: string): Observable<string> {
    const params = new HttpParams().set('urlPath', urlPath);
    return this.http.get(`${this.baseUrl}/canonical-url`, { params, responseType: 'text' });
  }

  getSitemapXml(): Observable<string> {
    return this.http.get(`${this.baseUrl}/sitemap.xml`, { responseType: 'text' });
  }

  getRobotsTxt(): Observable<string> {
    return this.http.get(`${this.baseUrl}/robots.txt`, { responseType: 'text' });
  }
}

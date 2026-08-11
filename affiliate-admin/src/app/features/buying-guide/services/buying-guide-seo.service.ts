import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../../environments/environment';
import { BuyingGuideSeoMetadata, BuyingGuideSeoMetadataRequest } from '../models/buying-guide-seo.model';

/**
 * Thin client for the shared /seo endpoints, scoped to BUYING_GUIDE entities.
 * SEO metadata is a generic, entity-agnostic record on the backend (Phase 10
 * owns its full admin surface); this client only covers what the Buying
 * Guide SEO tab needs today: read/create/update the one record linked to a
 * given guide.
 */
@Injectable({ providedIn: 'root' })
export class BuyingGuideSeoService {
  private readonly baseUrl = `${environment.apiBaseUrl}/seo`;

  constructor(private readonly http: HttpClient) {}

  getByGuideId(guideId: string): Observable<BuyingGuideSeoMetadata> {
    return this.http.get<BuyingGuideSeoMetadata>(`${this.baseUrl}/entity/BUYING_GUIDE/${guideId}`);
  }

  create(request: BuyingGuideSeoMetadataRequest): Observable<BuyingGuideSeoMetadata> {
    return this.http.post<BuyingGuideSeoMetadata>(this.baseUrl, request);
  }

  update(id: string, request: BuyingGuideSeoMetadataRequest): Observable<BuyingGuideSeoMetadata> {
    return this.http.put<BuyingGuideSeoMetadata>(`${this.baseUrl}/${id}`, request);
  }
}

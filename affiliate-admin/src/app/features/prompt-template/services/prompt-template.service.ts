import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../../environments/environment';
import { AiContentType, PromptTemplate } from '../models/prompt-template.model';
import {
  PromptTemplateRequest,
  PromptTemplateUpdateRequest,
  PromptTemplateVersionRequest,
} from '../models/prompt-template-request.model';
import { PromptTemplateVersion } from '../models/prompt-template-version.model';
import { PromptPreviewRequest, PromptPreviewResponse } from '../models/prompt-preview.model';

@Injectable({ providedIn: 'root' })
export class PromptTemplateService {
  private readonly baseUrl = `${environment.apiBaseUrl}/prompt-templates`;

  constructor(private readonly http: HttpClient) {}

  create(request: PromptTemplateRequest): Observable<PromptTemplate> {
    return this.http.post<PromptTemplate>(this.baseUrl, request);
  }

  update(id: string, request: PromptTemplateUpdateRequest): Observable<PromptTemplate> {
    return this.http.put<PromptTemplate>(`${this.baseUrl}/${id}`, request);
  }

  delete(id: string): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }

  getById(id: string): Observable<PromptTemplate> {
    return this.http.get<PromptTemplate>(`${this.baseUrl}/${id}`);
  }

  /** contentType is the only server-side filter; omit it to get every template. */
  getAll(contentType?: AiContentType): Observable<PromptTemplate[]> {
    const params = contentType ? new HttpParams().set('contentType', contentType) : undefined;
    return this.http.get<PromptTemplate[]>(this.baseUrl, { params });
  }

  activate(id: string): Observable<PromptTemplate> {
    return this.http.patch<PromptTemplate>(`${this.baseUrl}/${id}/activate`, {});
  }

  deactivate(id: string): Observable<PromptTemplate> {
    return this.http.patch<PromptTemplate>(`${this.baseUrl}/${id}/deactivate`, {});
  }

  createVersion(id: string, request: PromptTemplateVersionRequest): Observable<PromptTemplateVersion> {
    return this.http.post<PromptTemplateVersion>(`${this.baseUrl}/${id}/versions`, request);
  }

  /** Most recent version first. */
  getVersions(id: string): Observable<PromptTemplateVersion[]> {
    return this.http.get<PromptTemplateVersion[]>(`${this.baseUrl}/${id}/versions`);
  }

  getVersion(id: string, versionNumber: number): Observable<PromptTemplateVersion> {
    return this.http.get<PromptTemplateVersion>(`${this.baseUrl}/${id}/versions/${versionNumber}`);
  }

  /** Dry run - renders the template's current version with variables substituted, no AI provider is called. */
  preview(id: string, request: PromptPreviewRequest): Observable<PromptPreviewResponse> {
    return this.http.post<PromptPreviewResponse>(`${this.baseUrl}/${id}/preview`, request);
  }
}

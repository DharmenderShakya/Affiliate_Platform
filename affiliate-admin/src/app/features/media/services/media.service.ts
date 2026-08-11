import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../../environments/environment';
import { PaginatedResponse } from '../../../core/models/paginated-response.model';
import { Media, MediaModuleType } from '../models/media.model';
import { MediaResponse } from '../models/media-response.model';
import { MediaRenameRequest } from '../models/media-rename-request.model';
import { MediaFilter } from '../models/media-filter.model';
import { MediaSort } from '../models/media-sort.model';

@Injectable({ providedIn: 'root' })
export class MediaService {
  private readonly baseUrl = `${environment.apiBaseUrl}/media`;

  constructor(private readonly http: HttpClient) {}

  search(filter: MediaFilter, page: number, size: number, sort: MediaSort): Observable<PaginatedResponse<MediaResponse>> {
    return this.http.get<PaginatedResponse<MediaResponse>>(`${this.baseUrl}/search`, {
      params: this.buildParams(filter, page, size, sort),
    });
  }

  getById(id: string): Observable<MediaResponse> {
    return this.http.get<MediaResponse>(`${this.baseUrl}/${id}`);
  }

  upload(file: File, moduleType: MediaModuleType, referenceId?: string): Observable<MediaResponse> {
    const formData = new FormData();
    formData.append('file', file);
    this.appendMetadata(formData, moduleType, referenceId);
    return this.http.post<MediaResponse>(`${this.baseUrl}/upload`, formData);
  }

  uploadMultiple(files: File[], moduleType: MediaModuleType, referenceId?: string): Observable<MediaResponse[]> {
    const formData = new FormData();
    files.forEach((file) => formData.append('files', file));
    this.appendMetadata(formData, moduleType, referenceId);
    return this.http.post<MediaResponse[]>(`${this.baseUrl}/upload/multiple`, formData);
  }

  download(id: string): Observable<Blob> {
    return this.http.get(`${this.baseUrl}/download/${id}`, { responseType: 'blob' });
  }

  delete(id: string): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }

  restore(id: string): Observable<MediaResponse> {
    return this.http.patch<MediaResponse>(`${this.baseUrl}/${id}/restore`, {});
  }

  rename(id: string, request: MediaRenameRequest): Observable<MediaResponse> {
    return this.http.patch<MediaResponse>(`${this.baseUrl}/${id}/rename`, request);
  }

  /** Triggers a browser save using the file's own name - simpler than parsing Content-Disposition. */
  saveBlob(blob: Blob, media: Media): void {
    const url = URL.createObjectURL(blob);
    const anchor = document.createElement('a');
    anchor.href = url;
    anchor.download = media.originalFileName;
    anchor.click();
    URL.revokeObjectURL(url);
  }

  private appendMetadata(formData: FormData, moduleType: MediaModuleType, referenceId?: string): void {
    formData.append('moduleType', moduleType);
    if (referenceId) {
      formData.append('referenceId', referenceId);
    }
  }

  private buildParams(filter: MediaFilter, page: number, size: number, sort: MediaSort): HttpParams {
    let params = new HttpParams()
      .set('page', page)
      .set('size', size)
      .set('sort', `${sort.field},${sort.direction}`);

    if (filter.keyword.trim()) {
      params = params.set('keyword', filter.keyword.trim());
    }
    if (filter.moduleType !== 'all') {
      params = params.set('moduleType', filter.moduleType);
    }
    if (filter.mediaType !== 'all') {
      params = params.set('mediaType', filter.mediaType);
    }
    if (filter.active !== 'all') {
      params = params.set('active', filter.active === 'active');
    }
    if (filter.deleted !== 'all') {
      params = params.set('deleted', filter.deleted === 'trash');
    }
    if (filter.referenceId.trim()) {
      params = params.set('referenceId', filter.referenceId.trim());
    }

    return params;
  }
}

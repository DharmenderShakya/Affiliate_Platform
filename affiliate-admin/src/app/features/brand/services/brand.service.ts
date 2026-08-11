import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../../environments/environment';
import { BrandRequest } from '../models/brand-request.model';
import { BrandResponse } from '../models/brand-response.model';

@Injectable({ providedIn: 'root' })
export class BrandService {
  private readonly baseUrl = `${environment.apiBaseUrl}/brands`;

  constructor(private readonly http: HttpClient) {}

  getAll(): Observable<BrandResponse[]> {
    return this.http.get<BrandResponse[]>(this.baseUrl);
  }

  getById(id: string): Observable<BrandResponse> {
    return this.http.get<BrandResponse>(`${this.baseUrl}/${id}`);
  }

  create(request: BrandRequest): Observable<BrandResponse> {
    return this.http.post<BrandResponse>(this.baseUrl, request);
  }

  update(id: string, request: BrandRequest): Observable<BrandResponse> {
    return this.http.put<BrandResponse>(`${this.baseUrl}/${id}`, request);
  }

  delete(id: string): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }
}

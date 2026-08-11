import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../../environments/environment';
import { PaginatedResponse } from '../../../core/models/paginated-response.model';
import { ProductRequest } from '../models/product-request.model';
import { ProductResponse } from '../models/product-response.model';
import { ProductFilter } from '../models/product-filter.model';
import { ProductSort } from '../models/product-sort.model';

@Injectable({ providedIn: 'root' })
export class ProductService {
  private readonly baseUrl = `${environment.apiBaseUrl}/products`;

  constructor(private readonly http: HttpClient) {}

  /** GET /products/search - a strict superset of GET /products (adds an optional keyword). */
  search(
    filter: ProductFilter,
    page: number,
    size: number,
    sort: ProductSort,
  ): Observable<PaginatedResponse<ProductResponse>> {
    return this.http.get<PaginatedResponse<ProductResponse>>(`${this.baseUrl}/search`, {
      params: this.buildParams(filter, page, size, sort),
    });
  }

  getById(id: string): Observable<ProductResponse> {
    return this.http.get<ProductResponse>(`${this.baseUrl}/${id}`);
  }

  create(request: ProductRequest): Observable<ProductResponse> {
    return this.http.post<ProductResponse>(this.baseUrl, request);
  }

  update(id: string, request: ProductRequest): Observable<ProductResponse> {
    return this.http.put<ProductResponse>(`${this.baseUrl}/${id}`, request);
  }

  delete(id: string): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }

  publish(id: string): Observable<ProductResponse> {
    return this.http.patch<ProductResponse>(`${this.baseUrl}/${id}/publish`, {});
  }

  unpublish(id: string): Observable<ProductResponse> {
    return this.http.patch<ProductResponse>(`${this.baseUrl}/${id}/unpublish`, {});
  }

  activate(id: string): Observable<ProductResponse> {
    return this.http.patch<ProductResponse>(`${this.baseUrl}/${id}/activate`, {});
  }

  deactivate(id: string): Observable<ProductResponse> {
    return this.http.patch<ProductResponse>(`${this.baseUrl}/${id}/deactivate`, {});
  }

  private buildParams(filter: ProductFilter, page: number, size: number, sort: ProductSort): HttpParams {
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
    if (filter.brandId !== 'all') {
      params = params.set('brandId', filter.brandId);
    }
    if (filter.status !== 'all') {
      params = params.set('active', filter.status === 'active');
    }
    if (filter.published !== 'all') {
      params = params.set('published', filter.published === 'published');
    }
    if (filter.featured !== 'all') {
      params = params.set('featured', filter.featured === 'featured');
    }
    if (filter.minPrice != null) {
      params = params.set('minPrice', filter.minPrice);
    }
    if (filter.maxPrice != null) {
      params = params.set('maxPrice', filter.maxPrice);
    }

    return params;
  }
}

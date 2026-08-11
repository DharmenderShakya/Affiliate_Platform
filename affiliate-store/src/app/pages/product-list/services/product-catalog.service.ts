import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiConfigService } from '../../../core/services/api-config.service';
import { PagedResponse } from '../../../shared/models/paged-response.model';
import { Product } from '../../../shared/models/product.model';
import { ProductFilter } from '../models/product-filter.model';

/**
 * Talks to affiliate-api's /store/products surface. Every method shares
 * the same ProductFilter -> HttpParams mapping so the four listing pages
 * (general/category/brand/search) stay in sync with the backend's query
 * parameter contract in exactly one place.
 */
@Injectable({
  providedIn: 'root',
})
export class ProductCatalogService {
  constructor(
    private readonly http: HttpClient,
    private readonly apiConfig: ApiConfigService,
  ) {}

  list(filter: ProductFilter): Observable<PagedResponse<Product>> {
    const url = this.apiConfig.buildUrl('storeProducts');
    return this.http.get<PagedResponse<Product>>(url, { params: this.toParams(filter) });
  }

  search(filter: ProductFilter): Observable<PagedResponse<Product>> {
    const url = this.apiConfig.buildUrl('storeProducts', 'search');
    return this.http.get<PagedResponse<Product>>(url, { params: this.toParams(filter) });
  }

  byCategory(slug: string, filter: ProductFilter): Observable<PagedResponse<Product>> {
    const url = this.apiConfig.buildUrl('storeProducts', 'category', slug);
    return this.http.get<PagedResponse<Product>>(url, { params: this.toParams(filter, ['category']) });
  }

  byBrand(slug: string, filter: ProductFilter): Observable<PagedResponse<Product>> {
    const url = this.apiConfig.buildUrl('storeProducts', 'brand', slug);
    return this.http.get<PagedResponse<Product>>(url, { params: this.toParams(filter, ['brand']) });
  }

  private toParams(filter: ProductFilter, exclude: Array<keyof ProductFilter> = []): HttpParams {
    let params = new HttpParams();
    const entries = Object.entries(filter) as Array<[keyof ProductFilter, unknown]>;

    for (const [key, value] of entries) {
      if (exclude.includes(key) || value === undefined || value === null || value === '') {
        continue;
      }
      params = params.set(key, String(value));
    }

    return params;
  }
}

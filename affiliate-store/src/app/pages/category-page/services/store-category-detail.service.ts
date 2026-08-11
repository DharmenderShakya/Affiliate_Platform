import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiConfigService } from '../../../core/services/api-config.service';
import { PagedResponse } from '../../../shared/models/paged-response.model';
import { Product } from '../../../shared/models/product.model';
import { StoreCategorySummary } from '../../../shared/models/store-category-summary.model';
import { CategoryFilters } from '../models/category-filters.model';
import { CategoryProductFilter } from '../models/category-product-filter.model';

/** Talks to affiliate-api's /store/category/{slug} surface: single-category summary, filterable product listing and filter-sidebar metadata. */
@Injectable({
  providedIn: 'root',
})
export class StoreCategoryDetailService {
  constructor(
    private readonly http: HttpClient,
    private readonly apiConfig: ApiConfigService,
  ) {}

  getDetail(slug: string): Observable<StoreCategorySummary> {
    return this.http.get<StoreCategorySummary>(this.apiConfig.buildUrl('storeCategory', slug));
  }

  getProducts(slug: string, filter: CategoryProductFilter): Observable<PagedResponse<Product>> {
    return this.http.get<PagedResponse<Product>>(this.apiConfig.buildUrl('storeCategory', slug, 'products'), {
      params: this.toParams(filter),
    });
  }

  getFilters(slug: string): Observable<CategoryFilters> {
    return this.http.get<CategoryFilters>(this.apiConfig.buildUrl('storeCategory', slug, 'filters'));
  }

  private toParams(filter: CategoryProductFilter): HttpParams {
    let params = new HttpParams();
    const entries = Object.entries(filter) as Array<[keyof CategoryProductFilter, unknown]>;

    for (const [key, value] of entries) {
      if (value === undefined || value === null || value === '') {
        continue;
      }
      params = params.set(key, String(value));
    }

    return params;
  }
}

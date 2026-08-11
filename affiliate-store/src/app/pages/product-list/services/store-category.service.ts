import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable, throwError } from 'rxjs';
import { catchError, shareReplay } from 'rxjs/operators';
import { ApiConfigService } from '../../../core/services/api-config.service';
import { StoreCategorySummary } from '../../../shared/models/store-category-summary.model';

@Injectable({
  providedIn: 'root',
})
export class StoreCategoryService {
  /** Cached lazily on first call — nearly every page (home, product-list, category, brand, search, blog, buying-guide, comparison) injects this service, and the category list rarely changes within a session. */
  private cached$: Observable<StoreCategorySummary[]> | null = null;

  constructor(
    private readonly http: HttpClient,
    private readonly apiConfig: ApiConfigService,
  ) {}

  list(): Observable<StoreCategorySummary[]> {
    if (!this.cached$) {
      this.cached$ = this.http.get<StoreCategorySummary[]>(this.apiConfig.buildUrl('storeCategories')).pipe(
        // A failed request must not poison the cache forever — clear it so the next call retries the request.
        catchError((err: unknown) => {
          this.cached$ = null;
          return throwError(() => err);
        }),
        shareReplay({ bufferSize: 1, refCount: false }),
      );
    }
    return this.cached$;
  }
}

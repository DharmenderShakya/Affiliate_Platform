import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable, throwError } from 'rxjs';
import { catchError, shareReplay } from 'rxjs/operators';
import { StoreBrandSummary } from '../../shared/models/store-brand-summary.model';
import { ApiConfigService } from './api-config.service';

@Injectable({
  providedIn: 'root',
})
export class StoreBrandService {
  /** Cached lazily on first call — nearly every page (home, product-list, category, brand, search, comparison) injects this service, and the brand list rarely changes within a session. */
  private cached$: Observable<StoreBrandSummary[]> | null = null;

  constructor(
    private readonly http: HttpClient,
    private readonly apiConfig: ApiConfigService,
  ) {}

  list(): Observable<StoreBrandSummary[]> {
    if (!this.cached$) {
      this.cached$ = this.http.get<StoreBrandSummary[]>(this.apiConfig.buildUrl('storeBrands')).pipe(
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

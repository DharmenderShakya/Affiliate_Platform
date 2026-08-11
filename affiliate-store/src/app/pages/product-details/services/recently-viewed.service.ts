import { Injectable } from '@angular/core';
import { BehaviorSubject, Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import { BrowserStorageService } from '../../../core/services/browser-storage.service';
import { Product } from '../../../shared/models/product.model';

const STORAGE_KEY = 'affiliate-store.recently-viewed';
/** Configurable cap on stored entries — see Phase 11 spec's "Recently Viewed" default of 20. */
export const RECENTLY_VIEWED_LIMIT = 20;

/**
 * Per-visitor recently-viewed products, kept in localStorage (via
 * BrowserStorageService, SSR-safe) — real, dynamic per-user data (not
 * mocked), but inherently client-only. Reactive (items$/count$) so the
 * header badge and the dedicated /recently-viewed page update immediately
 * without a page reload.
 */
@Injectable({
  providedIn: 'root',
})
export class RecentlyViewedService {
  private readonly itemsSubject: BehaviorSubject<Product[]>;

  readonly items$: Observable<Product[]>;
  readonly count$: Observable<number>;

  constructor(private readonly storage: BrowserStorageService) {
    this.itemsSubject = new BehaviorSubject<Product[]>(this.storage.get<Product[]>(STORAGE_KEY, []));
    this.items$ = this.itemsSubject.asObservable();
    this.count$ = this.items$.pipe(map((items) => items.length));
  }

  getAll(excludeSlug?: string): Product[] {
    const items = this.itemsSubject.value;
    return excludeSlug ? items.filter((p) => p.slug !== excludeSlug) : items;
  }

  /** Records a product view, moving it to the front if already present, capped at RECENTLY_VIEWED_LIMIT. */
  record(product: Product): void {
    const existing = this.itemsSubject.value.filter((p) => p.slug !== product.slug);
    this.persist([product, ...existing].slice(0, RECENTLY_VIEWED_LIMIT));
  }

  remove(slug: string): void {
    this.persist(this.itemsSubject.value.filter((p) => p.slug !== slug));
  }

  clear(): void {
    this.persist([]);
  }

  private persist(items: Product[]): void {
    this.itemsSubject.next(items);
    this.storage.set(STORAGE_KEY, items);
  }
}

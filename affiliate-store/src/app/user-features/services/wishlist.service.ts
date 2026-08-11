import { Injectable } from '@angular/core';
import { BehaviorSubject, Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import { BrowserStorageService } from '../../core/services/browser-storage.service';
import { Product } from '../../shared/models/product.model';
import { WishlistItem } from '../models/wishlist-item.model';

const STORAGE_KEY = 'affiliate_wishlist';

/**
 * Guest-only wishlist backed by localStorage (via BrowserStorageService,
 * so it's SSR-safe automatically). Stores full Product snapshots — same
 * pattern as the existing RecentlyViewedService/RecentSearchService — since
 * Product carries nothing sensitive (no tokens/PII) and this avoids extra
 * round-trips to rehydrate cards on the wishlist page.
 *
 * affiliate-store has no authentication implementation at all today (no
 * login page, token service, or auth guard) and affiliate-api exposes no
 * wishlist endpoints. Per the phase's own rules ("if backend APIs don't
 * exist, use browser storage; structure services so sync can be added
 * later without rewriting the UI"), this service is guest-only for now.
 * The seam for future authenticated sync is this class itself: swap
 * persist()/the constructor's initial load to also read/write through an
 * authenticated API when one exists, without touching any component that
 * consumes items$/count$/ids$.
 */
@Injectable({
  providedIn: 'root',
})
export class WishlistService {
  private readonly itemsSubject: BehaviorSubject<WishlistItem[]>;

  readonly items$: Observable<WishlistItem[]>;
  readonly count$: Observable<number>;
  /** Set of wishlisted product ids, for cheap per-card "is this in the wishlist" lookups. */
  readonly ids$: Observable<Set<string>>;

  constructor(private readonly storage: BrowserStorageService) {
    this.itemsSubject = new BehaviorSubject<WishlistItem[]>(this.storage.get<WishlistItem[]>(STORAGE_KEY, []));
    this.items$ = this.itemsSubject.asObservable();
    this.count$ = this.items$.pipe(map((items) => items.length));
    this.ids$ = this.items$.pipe(map((items) => new Set(items.map((item) => item.product.id))));
  }

  getAll(): WishlistItem[] {
    return this.itemsSubject.value;
  }

  isInWishlist(productId: string): boolean {
    return this.itemsSubject.value.some((item) => item.product.id === productId);
  }

  add(product: Product): void {
    if (this.isInWishlist(product.id)) {
      return;
    }
    const item: WishlistItem = { product, addedAt: new Date().toISOString() };
    this.persist([item, ...this.itemsSubject.value]);
  }

  remove(productId: string): void {
    this.persist(this.itemsSubject.value.filter((item) => item.product.id !== productId));
  }

  toggle(product: Product): void {
    if (this.isInWishlist(product.id)) {
      this.remove(product.id);
    } else {
      this.add(product);
    }
  }

  clear(): void {
    this.persist([]);
  }

  private persist(items: WishlistItem[]): void {
    this.itemsSubject.next(items);
    this.storage.set(STORAGE_KEY, items);
  }
}

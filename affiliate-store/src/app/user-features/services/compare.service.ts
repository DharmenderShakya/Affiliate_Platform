import { Injectable } from '@angular/core';
import { BehaviorSubject, Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import { BrowserStorageService } from '../../core/services/browser-storage.service';
import { Product } from '../../shared/models/product.model';
import { CompareItem } from '../models/compare-item.model';

const STORAGE_KEY = 'affiliate_compare';

/** Configurable compare limit — see CompareButtonComponent/CompareService.add() for how it's enforced. */
export const MAX_COMPARE_PRODUCTS = 4;

export type CompareAddResult = 'added' | 'already_added' | 'limit_reached' | 'removed';

/**
 * Guest-only compare list backed by localStorage (via BrowserStorageService,
 * SSR-safe). Same guest-only rationale as WishlistService — no auth wired
 * into affiliate-store, no backend compare-list endpoints exist.
 */
@Injectable({
  providedIn: 'root',
})
export class CompareService {
  private readonly itemsSubject: BehaviorSubject<CompareItem[]>;

  readonly items$: Observable<CompareItem[]>;
  readonly count$: Observable<number>;
  readonly ids$: Observable<Set<string>>;

  constructor(private readonly storage: BrowserStorageService) {
    this.itemsSubject = new BehaviorSubject<CompareItem[]>(this.storage.get<CompareItem[]>(STORAGE_KEY, []));
    this.items$ = this.itemsSubject.asObservable();
    this.count$ = this.items$.pipe(map((items) => items.length));
    this.ids$ = this.items$.pipe(map((items) => new Set(items.map((item) => item.product.id))));
  }

  getAll(): CompareItem[] {
    return this.itemsSubject.value;
  }

  isInCompare(productId: string): boolean {
    return this.itemsSubject.value.some((item) => item.product.id === productId);
  }

  /** Never silently fails — the caller (CompareButtonComponent) reads the result to show a message when the limit is hit. */
  add(product: Product): CompareAddResult {
    if (this.isInCompare(product.id)) {
      return 'already_added';
    }
    if (this.itemsSubject.value.length >= MAX_COMPARE_PRODUCTS) {
      return 'limit_reached';
    }
    const item: CompareItem = { product, addedAt: new Date().toISOString() };
    this.persist([...this.itemsSubject.value, item]);
    return 'added';
  }

  remove(productId: string): void {
    this.persist(this.itemsSubject.value.filter((item) => item.product.id !== productId));
  }

  toggle(product: Product): CompareAddResult {
    if (this.isInCompare(product.id)) {
      this.remove(product.id);
      return 'removed';
    }
    return this.add(product);
  }

  clear(): void {
    this.persist([]);
  }

  private persist(items: CompareItem[]): void {
    this.itemsSubject.next(items);
    this.storage.set(STORAGE_KEY, items);
  }
}

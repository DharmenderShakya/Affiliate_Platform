import { isPlatformBrowser } from '@angular/common';
import { Inject, Injectable, PLATFORM_ID } from '@angular/core';

/**
 * SSR-safe localStorage abstraction. Angular Universal renders on the
 * server, where `window`/`localStorage` don't exist — every method checks
 * isPlatformBrowser() first and no-ops on the server instead of throwing.
 *
 * Feature services (Wishlist/Compare/RecentlyViewed/RecentSearch) each own
 * a single storage key and should call get/set/remove with that key. This
 * mirrors the pattern already used by RecentSearchService and
 * RecentlyViewedService, just factored out so new features don't
 * reimplement the same try/catch-around-JSON boilerplate.
 */
@Injectable({
  providedIn: 'root',
})
export class BrowserStorageService {
  private readonly isBrowser: boolean;

  constructor(@Inject(PLATFORM_ID) platformId: object) {
    this.isBrowser = isPlatformBrowser(platformId);
  }

  get<T>(key: string, fallback: T): T {
    if (!this.isBrowser) {
      return fallback;
    }
    try {
      const raw = localStorage.getItem(key);
      return raw ? (JSON.parse(raw) as T) : fallback;
    } catch {
      return fallback;
    }
  }

  set<T>(key: string, value: T): void {
    if (!this.isBrowser) {
      return;
    }
    try {
      localStorage.setItem(key, JSON.stringify(value));
    } catch {
      // Storage unavailable (private browsing, quota exceeded) - a nicety, fail silently.
    }
  }

  remove(key: string): void {
    if (!this.isBrowser) {
      return;
    }
    try {
      localStorage.removeItem(key);
    } catch {
      // ignore
    }
  }

  has(key: string): boolean {
    if (!this.isBrowser) {
      return false;
    }
    try {
      return localStorage.getItem(key) !== null;
    } catch {
      return false;
    }
  }

  /**
   * Wipes ALL of localStorage, not just this app's keys. Feature services
   * should almost always call remove(theirOwnKey) instead - this exists
   * only to fully satisfy the storage-abstraction contract.
   */
  clear(): void {
    if (!this.isBrowser) {
      return;
    }
    try {
      localStorage.clear();
    } catch {
      // ignore
    }
  }
}

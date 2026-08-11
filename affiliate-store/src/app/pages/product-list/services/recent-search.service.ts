import { isPlatformBrowser } from '@angular/common';
import { Inject, Injectable, PLATFORM_ID } from '@angular/core';

const STORAGE_KEY = 'affiliate-store.recent-searches';
const MAX_ENTRIES = 8;

/**
 * Per-visitor recent search terms, kept in localStorage - real, dynamic
 * data (not mocked), but inherently client-only. SSR-safe: reads/writes
 * are skipped entirely on the server and just return an empty list.
 */
@Injectable({
  providedIn: 'root',
})
export class RecentSearchService {
  private readonly isBrowser: boolean;

  constructor(@Inject(PLATFORM_ID) platformId: object) {
    this.isBrowser = isPlatformBrowser(platformId);
  }

  getAll(): string[] {
    if (!this.isBrowser) {
      return [];
    }

    try {
      const raw = localStorage.getItem(STORAGE_KEY);
      return raw ? (JSON.parse(raw) as string[]) : [];
    } catch {
      return [];
    }
  }

  add(term: string): void {
    if (!this.isBrowser) {
      return;
    }

    const trimmed = term.trim();
    if (!trimmed) {
      return;
    }

    const existing = this.getAll().filter((entry) => entry.toLowerCase() !== trimmed.toLowerCase());
    const updated = [trimmed, ...existing].slice(0, MAX_ENTRIES);

    try {
      localStorage.setItem(STORAGE_KEY, JSON.stringify(updated));
    } catch {
      // Storage unavailable (private browsing, quota) - recent searches are a nicety, fail silently.
    }
  }

  clear(): void {
    if (!this.isBrowser) {
      return;
    }
    try {
      localStorage.removeItem(STORAGE_KEY);
    } catch {
      // ignore
    }
  }
}

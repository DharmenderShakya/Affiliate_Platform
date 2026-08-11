import { isPlatformBrowser } from '@angular/common';
import { Inject, Injectable, PLATFORM_ID } from '@angular/core';

interface LargestContentfulPaintEntry extends PerformanceEntry {
  renderTime: number;
  loadTime: number;
}

interface LayoutShiftEntry extends PerformanceEntry {
  value: number;
  hadRecentInput: boolean;
}

/**
 * Lightweight, dependency-free Core Web Vitals logging — uses the native
 * PerformanceObserver API only (no web-vitals npm package, no analytics
 * SDK; this project has no existing performance/analytics tool to hook
 * into). Browser-only by construction: every observer is registered from
 * start(), which no-ops entirely on the server. Logs to the console today;
 * swap `log()` for a real analytics call if/when one is introduced.
 */
@Injectable({
  providedIn: 'root',
})
export class WebVitalsService {
  private readonly isBrowser: boolean;
  private started = false;

  constructor(@Inject(PLATFORM_ID) platformId: object) {
    this.isBrowser = isPlatformBrowser(platformId);
  }

  start(): void {
    if (!this.isBrowser || this.started || typeof PerformanceObserver === 'undefined') {
      return;
    }
    this.started = true;

    this.observe('largest-contentful-paint', (entries) => {
      const last = entries[entries.length - 1] as LargestContentfulPaintEntry | undefined;
      if (last) {
        this.log('LCP', last.renderTime || last.loadTime || last.startTime);
      }
    });

    this.observe('layout-shift', (entries) => {
      let clsValue = 0;
      for (const entry of entries as LayoutShiftEntry[]) {
        if (!entry.hadRecentInput) {
          clsValue += entry.value;
        }
      }
      this.log('CLS', clsValue, 3);
    });

    // 'event' timing entries approximate INP (Interaction to Next Paint) — not supported in every browser, fails silently via observe()'s try/catch.
    this.observe('event', (entries) => {
      for (const entry of entries) {
        this.log('INP (interaction)', entry.duration);
      }
    });

    this.observe('paint', (entries) => {
      const fcp = entries.find((entry) => entry.name === 'first-contentful-paint');
      if (fcp) {
        this.log('FCP', fcp.startTime);
      }
    });

    this.observe('navigation', (entries) => {
      const nav = entries[0] as PerformanceNavigationTiming | undefined;
      if (nav) {
        this.log('TTFB', nav.responseStart);
      }
    });
  }

  private observe(type: string, callback: (entries: PerformanceEntry[]) => void): void {
    try {
      const observer = new PerformanceObserver((list) => callback(list.getEntries()));
      observer.observe({ type, buffered: true } as PerformanceObserverInit);
    } catch {
      // Entry type not supported in this browser — skip silently, never break the app for it.
    }
  }

  private log(metric: string, value: number, decimals = 0): void {
    const rounded = Number(value.toFixed(decimals));
    // eslint-disable-next-line no-console
    console.log(`[WebVitals] ${metric}: ${rounded}`);
  }
}

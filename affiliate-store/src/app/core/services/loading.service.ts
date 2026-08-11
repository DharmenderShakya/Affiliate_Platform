import { Injectable } from '@angular/core';
import { BehaviorSubject } from 'rxjs';

/**
 * Tracks the number of in-flight HTTP requests so LoadingComponent
 * can show/hide a global indicator without every feature wiring its own flag.
 * Incremented/decremented by LoadingInterceptor.
 */
@Injectable({
  providedIn: 'root',
})
export class LoadingService {
  private readonly requestCount$ = new BehaviorSubject<number>(0);
  readonly isLoading$ = new BehaviorSubject<boolean>(false);

  show(): void {
    const next = this.requestCount$.value + 1;
    this.requestCount$.next(next);
    this.isLoading$.next(true);
  }

  hide(): void {
    const next = Math.max(0, this.requestCount$.value - 1);
    this.requestCount$.next(next);
    this.isLoading$.next(next > 0);
  }
}

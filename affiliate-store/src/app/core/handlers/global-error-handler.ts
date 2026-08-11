import { ErrorHandler, Injectable } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';

/**
 * Catches every uncaught exception in the app (template errors, RxJS
 * subscription errors, etc). HTTP failures are already normalized by
 * HttpErrorInterceptor, so this handler just logs them without duplicating
 * that work — its job is everything else that would otherwise crash silently,
 * which matters most during SSR where an uncaught error can fail the render.
 */
@Injectable()
export class GlobalErrorHandler implements ErrorHandler {
  handleError(error: unknown): void {
    if (error instanceof HttpErrorResponse) {
      return;
    }

    const resolvedError = (error as { rejection?: unknown })?.rejection ?? error;
    console.error('[GlobalErrorHandler] Unhandled error:', resolvedError);
  }
}

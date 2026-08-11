import { Injectable } from '@angular/core';
import {
  HttpErrorResponse,
  HttpEvent,
  HttpHandler,
  HttpInterceptor,
  HttpRequest,
} from '@angular/common/http';
import { Observable, throwError } from 'rxjs';
import { catchError } from 'rxjs/operators';

/**
 * Normalizes every failed HTTP call into a single user-facing message and
 * logs the technical detail, then rethrows so callers can still branch on
 * status code (e.g. redirect on 401) without duplicating the parsing logic.
 */
@Injectable()
export class HttpErrorInterceptor implements HttpInterceptor {
  intercept(request: HttpRequest<unknown>, next: HttpHandler): Observable<HttpEvent<unknown>> {
    return next.handle(request).pipe(
      catchError((error: HttpErrorResponse) => {
        const userMessage = this.resolveUserMessage(error);

        console.error(
          `[HttpErrorInterceptor] ${request.method} ${request.url} failed with status ${error.status}: ${error.message}`,
        );

        return throwError(() => ({ ...error, userMessage }));
      }),
    );
  }

  private resolveUserMessage(error: HttpErrorResponse): string {
    if (error.status === 0) {
      return 'Unable to reach the server. Please check your connection and try again.';
    }
    if (error.status === 404) {
      return 'The requested resource could not be found.';
    }
    if (error.status >= 500) {
      return 'Something went wrong on our end. Please try again shortly.';
    }
    return error.error?.message ?? 'The request could not be completed.';
  }
}

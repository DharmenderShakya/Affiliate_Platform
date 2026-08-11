import { Injectable } from '@angular/core';
import {
  HttpBackend,
  HttpClient,
  HttpErrorResponse,
  HttpEvent,
  HttpHandler,
  HttpInterceptor,
  HttpRequest,
} from '@angular/common/http';
import { Router } from '@angular/router';
import { BehaviorSubject, Observable, throwError } from 'rxjs';
import { catchError, filter, switchMap, take } from 'rxjs/operators';
import { environment } from '../../../environments/environment';
import { AuthResponse } from '../models/auth-response.model';
import { TokenStorageService } from '../services/token-storage.service';

@Injectable()
export class JwtInterceptor implements HttpInterceptor {
  private isRefreshing = false;
  private readonly refreshTokenSubject = new BehaviorSubject<string | null>(null);
  private readonly http: HttpClient;

  constructor(
    private readonly tokenStorage: TokenStorageService,
    private readonly router: Router,
    handler: HttpBackend,
  ) {
    // A raw HttpClient bound directly to the backend, bypassing the
    // interceptor chain, so the refresh call never re-enters this interceptor.
    this.http = new HttpClient(handler);
  }

  intercept(request: HttpRequest<unknown>, next: HttpHandler): Observable<HttpEvent<unknown>> {
    if (this.isAuthEndpoint(request.url)) {
      return next.handle(request);
    }

    const accessToken = this.tokenStorage.getAccessToken();
    const authorizedRequest = accessToken ? this.addToken(request, accessToken) : request;

    return next.handle(authorizedRequest).pipe(
      catchError((error: unknown) => {
        if (error instanceof HttpErrorResponse && error.status === 401) {
          return this.handle401(request, next);
        }
        return throwError(() => error);
      }),
    );
  }

  private handle401(request: HttpRequest<unknown>, next: HttpHandler): Observable<HttpEvent<unknown>> {
    const refreshToken = this.tokenStorage.getRefreshToken();

    if (!refreshToken) {
      this.logout();
      return throwError(() => new Error('Session expired. Please sign in again.'));
    }

    if (!this.isRefreshing) {
      this.isRefreshing = true;
      this.refreshTokenSubject.next(null);

      return this.refreshAccessToken(refreshToken).pipe(
        switchMap((response) => {
          this.isRefreshing = false;
          this.tokenStorage.setTokens(response.accessToken, response.refreshToken);
          this.refreshTokenSubject.next(response.accessToken);
          return next.handle(this.addToken(request, response.accessToken));
        }),
        catchError((error: unknown) => {
          this.isRefreshing = false;
          this.logout();
          return throwError(() => error);
        }),
      );
    }

    return this.refreshTokenSubject.pipe(
      filter((token): token is string => token !== null),
      take(1),
      switchMap((token) => next.handle(this.addToken(request, token))),
    );
  }

  private refreshAccessToken(refreshToken: string): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${environment.apiBaseUrl}/auth/refresh`, { refreshToken });
  }

  private addToken(request: HttpRequest<unknown>, token: string): HttpRequest<unknown> {
    return request.clone({ setHeaders: { Authorization: `Bearer ${token}` } });
  }

  private isAuthEndpoint(url: string): boolean {
    return url.includes('/auth/');
  }

  private logout(): void {
    this.tokenStorage.clear();
    this.router.navigate(['/login']);
  }
}

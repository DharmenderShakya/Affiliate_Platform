import { InjectionToken } from '@angular/core';

/**
 * Minimal shape of what a page needs to change the HTTP status of the
 * in-flight SSR response — deliberately not `express.Response` so this file
 * (imported by browser-compiled components like NotFoundComponent) never
 * pulls a server-only type into the browser bundle. Provided per-request
 * from src/server.ts; absent in the browser, so every consumer must inject
 * it with `@Optional()`.
 */
export interface ResponseStatusSetter {
  status(code: number): void;
}

export const RESPONSE_STATUS = new InjectionToken<ResponseStatusSetter>('RESPONSE_STATUS');

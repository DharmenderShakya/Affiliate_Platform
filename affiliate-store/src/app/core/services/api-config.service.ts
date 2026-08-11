import { Injectable } from '@angular/core';
import { environment } from '../../../environments/environment';
import { API_ENDPOINTS, ApiEndpointKey } from '../config/api-endpoints';

/**
 * Single source of truth for building affiliate-api URLs.
 * Feature services should call buildUrl() instead of concatenating
 * environment.apiBaseUrl with literal strings.
 */
@Injectable({
  providedIn: 'root',
})
export class ApiConfigService {
  readonly baseUrl: string = environment.apiBaseUrl;

  buildUrl(endpointKey: ApiEndpointKey, ...segments: Array<string | number>): string {
    const resourcePath = API_ENDPOINTS[endpointKey];
    const parts = [resourcePath, ...segments.map(String)].filter(Boolean);
    return `${this.baseUrl}/${parts.join('/')}`;
  }
}

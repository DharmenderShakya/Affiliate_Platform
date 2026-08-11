import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiConfigService } from '../../../core/services/api-config.service';
import { StoreHomeResponse } from '../models/store-home-response.model';

@Injectable({
  providedIn: 'root',
})
export class StoreHomeService {
  constructor(
    private readonly http: HttpClient,
    private readonly apiConfig: ApiConfigService,
  ) {}

  getHome(): Observable<StoreHomeResponse> {
    return this.http.get<StoreHomeResponse>(this.apiConfig.buildUrl('storeHome'));
  }
}

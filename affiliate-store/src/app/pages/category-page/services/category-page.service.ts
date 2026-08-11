import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiConfigService } from '../../../core/services/api-config.service';
import { CategoryPage } from '../models/category-page.model';

/** Talks to affiliate-api's Category Page Builder read endpoint - the single source of truth the dynamic category page renders against. */
@Injectable({
  providedIn: 'root',
})
export class CategoryPageService {
  constructor(
    private readonly http: HttpClient,
    private readonly apiConfig: ApiConfigService,
  ) {}

  getPage(slug: string): Observable<CategoryPage> {
    return this.http.get<CategoryPage>(this.apiConfig.buildUrl('categoryPages', 'slug', slug));
  }
}

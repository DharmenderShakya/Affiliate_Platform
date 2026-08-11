import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../../environments/environment';
import { PaginatedResponse } from '../../../core/models/paginated-response.model';
import { Setting } from '../models/setting.model';
import { SettingFilter } from '../models/setting-filter.model';
import { SettingGroup, SettingGroupRequest, SettingGroupWithSettings } from '../models/setting-group.model';
import { SettingDefinition, SettingImportResult } from '../models/setting-import.model';
import { BulkSettingUpdateResult, SettingResetResult, SettingValueUpdate } from '../models/setting-bulk-update.model';

/**
 * Client for the /settings endpoints. Deliberately does NOT call POST /settings, PUT /settings/{id},
 * or GET/PUT/DELETE /settings/groups/{id} - those all require a SettingGroup's internal numeric id,
 * which no response ever returns (see SettingGroup model). Defining/editing a setting's full
 * definition goes through `importOne`, a thin wrapper over the group-name-based import upsert.
 */
@Injectable({ providedIn: 'root' })
export class SettingService {
  private readonly baseUrl = `${environment.apiBaseUrl}/settings`;

  constructor(private readonly http: HttpClient) {}

  search(filter: SettingFilter, page: number, size: number): Observable<PaginatedResponse<Setting>> {
    let params = new HttpParams().set('page', page).set('size', size);
    if (filter.keyword.trim()) {
      params = params.set('keyword', filter.keyword.trim());
    }
    if (filter.settingType !== 'all') {
      params = params.set('settingType', filter.settingType);
    }
    if (filter.active !== 'all') {
      params = params.set('active', filter.active === 'active');
    }
    if (filter.required !== 'all') {
      params = params.set('required', filter.required === 'required');
    }
    if (filter.encrypted !== 'all') {
      params = params.set('encrypted', filter.encrypted === 'encrypted');
    }
    return this.http.get<PaginatedResponse<Setting>>(this.baseUrl, { params });
  }

  getById(id: string): Observable<Setting> {
    return this.http.get<Setting>(`${this.baseUrl}/id/${id}`);
  }

  getByKey(key: string): Observable<Setting> {
    return this.http.get<Setting>(`${this.baseUrl}/${key}`);
  }

  delete(id: string): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }

  /** The common "save settings page" action - updates just values, leaving every other field untouched. */
  updateValues(settings: SettingValueUpdate[]): Observable<BulkSettingUpdateResult> {
    return this.http.put<BulkSettingUpdateResult>(this.baseUrl, { settings });
  }

  getAllGroups(): Observable<SettingGroup[]> {
    return this.http.get<SettingGroup[]>(`${this.baseUrl}/groups`);
  }

  createGroup(request: SettingGroupRequest): Observable<SettingGroup> {
    return this.http.post<SettingGroup>(`${this.baseUrl}/groups`, request);
  }

  getGroupedSettings(): Observable<SettingGroupWithSettings[]> {
    return this.http.get<SettingGroupWithSettings[]>(`${this.baseUrl}/grouped`);
  }

  exportSettings(): Observable<SettingDefinition[]> {
    return this.http.get<SettingDefinition[]>(`${this.baseUrl}/export`);
  }

  importSettings(settings: SettingDefinition[]): Observable<SettingImportResult> {
    return this.http.post<SettingImportResult>(`${this.baseUrl}/import`, { settings });
  }

  /** Create or fully redefine one setting, working around the unreachable create/update endpoints. */
  importOne(definition: SettingDefinition): Observable<SettingImportResult> {
    return this.importSettings([definition]);
  }

  /** Omit settingKeys (or pass an empty array) to reset every setting to its default. */
  resetToDefault(settingKeys?: string[]): Observable<SettingResetResult> {
    return this.http.post<SettingResetResult>(`${this.baseUrl}/reset`, settingKeys?.length ? { settingKeys } : {});
  }
}

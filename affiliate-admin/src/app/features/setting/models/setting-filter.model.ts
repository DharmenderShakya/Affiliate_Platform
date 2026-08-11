import { SettingType } from './setting.model';

export type SettingActiveFilter = 'all' | 'active' | 'inactive';
export type SettingRequiredFilter = 'all' | 'required' | 'optional';
export type SettingEncryptedFilter = 'all' | 'encrypted' | 'plain';

/**
 * Filter criteria sent as query params to GET /settings. No group filter - the backend's
 * settingGroupId query param takes the group's internal numeric id, which is never exposed by
 * any response (see SettingGroup). Browse a specific group's settings via the Grouped page
 * (GET /settings/grouped) instead.
 */
export interface SettingFilter {
  keyword: string;
  settingType: SettingType | 'all';
  active: SettingActiveFilter;
  required: SettingRequiredFilter;
  encrypted: SettingEncryptedFilter;
}

export const DEFAULT_SETTING_FILTER: SettingFilter = {
  keyword: '',
  settingType: 'all',
  active: 'all',
  required: 'all',
  encrypted: 'all',
};

export type SettingType = 'TEXT' | 'NUMBER' | 'BOOLEAN' | 'PASSWORD' | 'JSON' | 'URL' | 'EMAIL';

export const SETTING_TYPE_OPTIONS: SettingType[] = ['TEXT', 'NUMBER', 'BOOLEAN', 'PASSWORD', 'JSON', 'URL', 'EMAIL'];

export const MASKED_VALUE = '********';

/**
 * Domain model for one application setting - shape of the backend's SettingResponse.
 * settingValue/defaultValue are masked ("********") by the backend whenever encrypted is true;
 * the real decrypted value is never returned over the API.
 */
export interface Setting {
  id: string;
  settingGroupId: string;
  settingGroupName: string;
  settingKey: string;
  settingLabel: string;
  settingValue: string | null;
  defaultValue: string | null;
  settingType: SettingType;
  required: boolean;
  editable: boolean;
  encrypted: boolean;
  placeholder: string | null;
  helpText: string | null;
  displayOrder: number;
  active: boolean;
  createdById: string | null;
  createdByName: string | null;
  updatedById: string | null;
  updatedByName: string | null;
  createdAt: string;
  updatedAt: string;
}

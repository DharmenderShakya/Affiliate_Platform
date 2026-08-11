import { Setting, SettingType } from './setting.model';

/**
 * Portable, round-trippable setting representation shared by GET /settings/export and
 * POST /settings/import. References its group by name, not id - the only setting fields the
 * broken group-id issue doesn't affect. Also used as the vehicle for the Add/Edit Setting editor:
 * POST /settings/import upserts by settingKey and covers every field, making it a full working
 * substitute for the otherwise-unreachable POST/PUT /settings endpoints (see SettingGroup).
 */
export interface SettingDefinition {
  settingGroupName: string;
  settingKey: string;
  settingLabel: string;
  settingValue?: string | null;
  defaultValue?: string | null;
  settingType: SettingType;
  required?: boolean;
  editable?: boolean;
  encrypted?: boolean;
  placeholder?: string;
  helpText?: string;
  displayOrder?: number;
}

export interface BulkOperationFailure {
  identifier: string;
  errorMessage: string;
}

export interface SettingImportResult {
  imported: Setting[];
  failed: BulkOperationFailure[];
}

import { Setting } from './setting.model';
import { BulkOperationFailure } from './setting-import.model';

/** One entry in a bulk value-only save - the common "settings page save" action. */
export interface SettingValueUpdate {
  settingKey: string;
  settingValue: string | null;
}

export interface BulkSettingUpdateResult {
  updated: Setting[];
  failed: BulkOperationFailure[];
}

export interface SettingResetResult {
  reset: Setting[];
  failed: BulkOperationFailure[];
}

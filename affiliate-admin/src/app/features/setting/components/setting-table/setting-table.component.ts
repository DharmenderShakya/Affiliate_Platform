import { Component, EventEmitter, Input, Output } from '@angular/core';
import { MASKED_VALUE, Setting } from '../../models/setting.model';

@Component({
  selector: 'app-setting-table',
  templateUrl: './setting-table.component.html',
  styleUrls: ['./setting-table.component.scss'],
  standalone: false,
})
export class SettingTableComponent {
  @Input() settings: Setting[] = [];
  @Input() loading = false;

  @Output() readonly edit = new EventEmitter<Setting>();
  @Output() readonly resetRequested = new EventEmitter<Setting>();
  @Output() readonly deleteRequested = new EventEmitter<Setting>();

  readonly skeletonRows = Array.from({ length: 6 });
  readonly maskedValue = MASKED_VALUE;

  displayValue(setting: Setting): string {
    if (setting.encrypted) {
      return this.maskedValue;
    }
    if (!setting.settingValue) {
      return '—';
    }
    return setting.settingValue.length > 60 ? `${setting.settingValue.slice(0, 60)}…` : setting.settingValue;
  }
}

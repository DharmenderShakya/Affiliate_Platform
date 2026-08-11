import { Component, EventEmitter, Input, OnChanges, Output, SimpleChanges } from '@angular/core';
import { FormControl, FormGroup } from '@angular/forms';
import { SettingGroupWithSettings } from '../../models/setting-group.model';
import { SettingValueUpdate } from '../../models/setting-bulk-update.model';
import { SettingService } from '../../services/setting.service';
import { ToastService } from '../../../../shared/services/toast.service';

/**
 * One group's settings as an inline bulk-value-edit form - the common "settings page save"
 * workflow, backed by PUT /settings (values only).
 *
 * Encrypted settings are never pre-filled with the masked value the API returns for them
 * (unlike the update-values endpoint, that mask isn't a sentinel it recognizes - it would
 * literally re-encrypt the string "********" over the real secret). Their fields start blank
 * with a "leave blank to keep current value" hint, and are only included in the save payload
 * when the admin actually types something.
 */
@Component({
  selector: 'app-setting-group-card',
  templateUrl: './setting-group-card.component.html',
  styleUrls: ['./setting-group-card.component.scss'],
  standalone: false,
})
export class SettingGroupCardComponent implements OnChanges {
  @Input({ required: true }) group!: SettingGroupWithSettings;
  @Output() readonly saved = new EventEmitter<void>();

  form = new FormGroup<Record<string, FormControl<string | null>>>({});
  saving = false;

  private initialValues: Record<string, string> = {};

  constructor(
    private readonly settingService: SettingService,
    private readonly toast: ToastService,
  ) {}

  get sortedSettings() {
    return [...this.group.settings].sort((a, b) => a.displayOrder - b.displayOrder);
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['group']) {
      this.buildForm();
    }
  }

  onSave(): void {
    const updates: SettingValueUpdate[] = [];

    for (const setting of this.group.settings) {
      const control = this.form.controls[setting.settingKey];
      if (!control) {
        continue;
      }
      const value = control.value ?? '';

      if (setting.encrypted) {
        if (value.trim()) {
          updates.push({ settingKey: setting.settingKey, settingValue: value });
        }
        continue;
      }

      if (value !== (this.initialValues[setting.settingKey] ?? '')) {
        updates.push({ settingKey: setting.settingKey, settingValue: value });
      }
    }

    if (updates.length === 0) {
      this.toast.error('No changes to save.');
      return;
    }

    this.saving = true;
    this.settingService.updateValues(updates).subscribe({
      next: (result) => {
        this.saving = false;
        if (result.failed.length > 0) {
          this.toast.error(`${result.failed.length} setting(s) failed to save: ${result.failed.map((f) => f.identifier).join(', ')}`);
        } else {
          this.toast.success(`${result.updated.length} setting(s) saved.`);
        }
        this.saved.emit();
      },
      error: (error) => {
        this.saving = false;
        this.toast.error(error?.error?.message ?? 'Unable to save settings.');
      },
    });
  }

  private buildForm(): void {
    const controls: Record<string, FormControl<string | null>> = {};
    const initial: Record<string, string> = {};

    for (const setting of this.group.settings) {
      const value = setting.encrypted ? '' : (setting.settingValue ?? '');
      controls[setting.settingKey] = new FormControl<string | null>({ value, disabled: !setting.editable });
      initial[setting.settingKey] = value;
    }

    this.form = new FormGroup(controls);
    this.initialValues = initial;
  }
}

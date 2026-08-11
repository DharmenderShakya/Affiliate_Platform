import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { FormBuilder, FormControl, FormGroup, Validators } from '@angular/forms';
import { SETTING_TYPE_OPTIONS, Setting } from '../../models/setting.model';
import { SettingGroup } from '../../models/setting-group.model';
import { SettingDefinition } from '../../models/setting-import.model';
import { SettingService } from '../../services/setting.service';
import { ToastService } from '../../../../shared/services/toast.service';

const KEY_PATTERN = /^[a-z0-9]+(?:[._][a-z0-9]+)*$/;

/**
 * Add/Edit Setting. Both create and edit save through POST /settings/import as a single-item
 * batch - the real POST/PUT /settings endpoints require a SettingGroup's internal numeric id,
 * which is never exposed by any response, so they can't be called from here (see SettingGroup
 * model). Import upserts by settingKey and covers every field except `active`, which the import
 * path always forces to true server-side - there's no reachable way to deactivate a setting, so
 * that toggle isn't offered here.
 */
@Component({
  selector: 'app-setting-editor',
  templateUrl: './setting-editor.component.html',
  styleUrls: ['./setting-editor.component.scss'],
  standalone: false,
})
export class SettingEditorComponent implements OnInit {
  readonly form: FormGroup;
  readonly typeOptions = SETTING_TYPE_OPTIONS;

  isEditMode = false;
  loading = false;
  saving = false;
  errorMessage: string | null = null;

  groupOptions: SettingGroup[] = [];
  existing: Setting | null = null;
  changeSecretValue = false;

  private id: string | null = null;

  constructor(
    private readonly fb: FormBuilder,
    private readonly route: ActivatedRoute,
    private readonly router: Router,
    private readonly settingService: SettingService,
    private readonly toast: ToastService,
  ) {
    this.form = this.fb.group({
      settingGroupName: ['', [Validators.required, Validators.maxLength(100)]],
      settingKey: ['', [Validators.required, Validators.maxLength(150), Validators.pattern(KEY_PATTERN)]],
      settingLabel: ['', [Validators.required, Validators.maxLength(200)]],
      settingValue: [''],
      defaultValue: [''],
      settingType: ['TEXT', Validators.required],
      required: [false],
      editable: [true],
      encrypted: [false],
      placeholder: ['', Validators.maxLength(255)],
      helpText: ['', Validators.maxLength(500)],
      displayOrder: [0],
    });
  }

  ngOnInit(): void {
    this.settingService.getAllGroups().subscribe({
      next: (groups) => (this.groupOptions = groups),
      error: () => undefined,
    });

    this.id = this.route.snapshot.paramMap.get('id');
    this.isEditMode = !!this.id;

    if (this.id) {
      this.loading = true;
      this.settingService.getById(this.id).subscribe({
        next: (setting) => {
          this.existing = setting;
          this.patchForm(setting);
          this.loading = false;
        },
        error: (error) => {
          this.loading = false;
          this.errorMessage = error?.error?.message ?? 'Unable to load this setting.';
        },
      });
    }
  }

  get settingKey() {
    return this.form.get('settingKey')!;
  }

  get settingLabel() {
    return this.form.get('settingLabel')!;
  }

  get settingGroupName() {
    return this.form.get('settingGroupName')!;
  }

  get settingValueControl(): FormControl {
    return this.form.get('settingValue') as FormControl;
  }

  get defaultValueControl(): FormControl {
    return this.form.get('defaultValue') as FormControl;
  }

  get isEncrypted(): boolean {
    return !!this.form.value.encrypted;
  }

  onToggleChangeSecret(): void {
    this.changeSecretValue = !this.changeSecretValue;
    if (!this.changeSecretValue) {
      this.form.patchValue({ settingValue: '', defaultValue: '' });
    }
  }

  onSubmit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const value = this.form.getRawValue();
    const secretUntouched = this.isEditMode && this.isEncrypted && !this.changeSecretValue;

    const definition: SettingDefinition = {
      settingGroupName: value.settingGroupName.trim(),
      settingKey: value.settingKey.trim(),
      settingLabel: value.settingLabel.trim(),
      settingValue: secretUntouched ? undefined : (value.settingValue?.trim() || null),
      defaultValue: secretUntouched ? undefined : (value.defaultValue?.trim() || null),
      settingType: value.settingType,
      required: value.required,
      editable: value.editable,
      encrypted: value.encrypted,
      placeholder: value.placeholder?.trim() || undefined,
      helpText: value.helpText?.trim() || undefined,
      displayOrder: value.displayOrder,
    };

    this.saving = true;
    this.errorMessage = null;

    this.settingService.importOne(definition).subscribe({
      next: (result) => {
        this.saving = false;
        if (result.failed.length > 0) {
          this.errorMessage = result.failed[0].errorMessage;
          return;
        }
        this.toast.success(`Setting "${definition.settingLabel}" saved.`);
        this.router.navigate(['/settings/list']);
      },
      error: (error) => {
        this.saving = false;
        this.errorMessage = error?.error?.message ?? 'Unable to save this setting.';
      },
    });
  }

  onCancel(): void {
    this.router.navigate(['/settings/list']);
  }

  private patchForm(setting: Setting): void {
    this.form.patchValue({
      settingGroupName: setting.settingGroupName,
      settingKey: setting.settingKey,
      settingLabel: setting.settingLabel,
      settingValue: setting.encrypted ? '' : (setting.settingValue ?? ''),
      defaultValue: setting.encrypted ? '' : (setting.defaultValue ?? ''),
      settingType: setting.settingType,
      required: setting.required,
      editable: setting.editable,
      encrypted: setting.encrypted,
      placeholder: setting.placeholder ?? '',
      helpText: setting.helpText ?? '',
      displayOrder: setting.displayOrder,
    });
    this.settingKey.disable();
  }
}

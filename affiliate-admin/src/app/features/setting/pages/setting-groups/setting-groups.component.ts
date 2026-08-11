import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { SettingGroup } from '../../models/setting-group.model';
import { SettingService } from '../../services/setting.service';
import { ToastService } from '../../../../shared/services/toast.service';

/**
 * Groups are list + create only - there's no working edit/delete for an existing group, since
 * GET/PUT/DELETE /settings/groups/{id} take the group's internal numeric id, which no response
 * ever returns (see SettingGroup model). A group's own description/order/active flag can only be
 * set at creation time.
 */
@Component({
  selector: 'app-setting-groups',
  templateUrl: './setting-groups.component.html',
  styleUrls: ['./setting-groups.component.scss'],
  standalone: false,
})
export class SettingGroupsComponent implements OnInit {
  groups: SettingGroup[] = [];
  loading = true;
  errorMessage: string | null = null;

  addFormVisible = false;
  readonly form: FormGroup;
  submitting = false;

  constructor(
    private readonly fb: FormBuilder,
    private readonly settingService: SettingService,
    private readonly toast: ToastService,
  ) {
    this.form = this.fb.nonNullable.group({
      groupName: ['', [Validators.required, Validators.maxLength(100)]],
      description: ['', Validators.maxLength(500)],
      displayOrder: [0],
      active: [true],
    });
  }

  ngOnInit(): void {
    this.load();
  }

  get sortedGroups(): SettingGroup[] {
    return [...this.groups].sort((a, b) => a.displayOrder - b.displayOrder);
  }

  get groupName() {
    return this.form.get('groupName')!;
  }

  onOpenAddForm(): void {
    this.addFormVisible = true;
    this.form.reset({ groupName: '', description: '', displayOrder: this.groups.length, active: true });
  }

  onCancelAdd(): void {
    this.addFormVisible = false;
  }

  onSubmit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const value = this.form.getRawValue();
    this.submitting = true;

    this.settingService
      .createGroup({
        groupName: value.groupName.trim(),
        description: value.description?.trim() || undefined,
        displayOrder: value.displayOrder,
        active: value.active,
      })
      .subscribe({
        next: (group) => {
          this.submitting = false;
          this.addFormVisible = false;
          this.toast.success(`Group "${group.groupName}" created.`);
          this.load();
        },
        error: (error) => {
          this.submitting = false;
          this.toast.error(error?.error?.message ?? 'Unable to create group.');
        },
      });
  }

  private load(): void {
    this.loading = true;
    this.settingService.getAllGroups().subscribe({
      next: (groups) => {
        this.groups = groups;
        this.loading = false;
      },
      error: (error) => {
        this.loading = false;
        this.errorMessage = error?.error?.message ?? 'Unable to load setting groups.';
      },
    });
  }
}

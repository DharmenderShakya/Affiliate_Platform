import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { Setting } from '../../models/setting.model';
import { DEFAULT_SETTING_FILTER, SettingFilter } from '../../models/setting-filter.model';
import { SettingService } from '../../services/setting.service';
import { ToastService } from '../../../../shared/services/toast.service';

@Component({
  selector: 'app-setting-list',
  templateUrl: './setting-list.component.html',
  styleUrls: ['./setting-list.component.scss'],
  standalone: false,
})
export class SettingListComponent implements OnInit {
  settings: Setting[] = [];
  loading = true;
  errorMessage: string | null = null;

  filter: SettingFilter = { ...DEFAULT_SETTING_FILTER };
  page = 0;
  pageSize = 20;
  readonly pageSizeOptions = [10, 20, 50];
  totalElements = 0;
  totalPages = 0;

  resetTarget: Setting | null = null;
  resetBusy = false;

  deleteTarget: Setting | null = null;
  deleteBusy = false;

  constructor(
    private readonly settingService: SettingService,
    private readonly router: Router,
    private readonly toast: ToastService,
  ) {}

  ngOnInit(): void {
    this.load();
  }

  get pageNumbers(): number[] {
    const windowSize = 7;
    let start = Math.max(0, this.page - Math.floor(windowSize / 2));
    const end = Math.min(this.totalPages, start + windowSize);
    start = Math.max(0, end - windowSize);
    return Array.from({ length: end - start }, (_, index) => start + index);
  }

  onFilterChange(filter: SettingFilter): void {
    this.filter = filter;
    this.page = 0;
    this.load();
  }

  onPageChange(page: number): void {
    if (page >= 0 && page < this.totalPages) {
      this.page = page;
      this.load();
    }
  }

  onPageSizeChange(size: number): void {
    this.pageSize = size;
    this.page = 0;
    this.load();
  }

  onEdit(setting: Setting): void {
    this.router.navigate(['/settings', setting.id, 'edit']);
  }

  onResetRequest(setting: Setting): void {
    this.resetTarget = setting;
  }

  onResetCancel(): void {
    this.resetTarget = null;
  }

  onResetConfirm(): void {
    if (!this.resetTarget) {
      return;
    }
    const target = this.resetTarget;
    this.resetBusy = true;

    this.settingService.resetToDefault([target.settingKey]).subscribe({
      next: (result) => {
        this.resetBusy = false;
        this.resetTarget = null;
        if (result.failed.length > 0) {
          this.toast.error(result.failed[0].errorMessage);
        } else {
          this.toast.success(`"${target.settingLabel}" reset to its default value.`);
        }
        this.load();
      },
      error: (error) => {
        this.resetBusy = false;
        this.toast.error(error?.error?.message ?? 'Unable to reset this setting.');
      },
    });
  }

  onDeleteRequest(setting: Setting): void {
    this.deleteTarget = setting;
  }

  onDeleteCancel(): void {
    this.deleteTarget = null;
  }

  onDeleteConfirm(): void {
    if (!this.deleteTarget) {
      return;
    }
    const target = this.deleteTarget;
    this.deleteBusy = true;

    this.settingService.delete(target.id).subscribe({
      next: () => {
        this.deleteBusy = false;
        this.deleteTarget = null;
        this.toast.success(`Setting "${target.settingLabel}" deleted.`);
        this.load();
      },
      error: (error) => {
        this.deleteBusy = false;
        this.toast.error(error?.error?.message ?? 'Unable to delete this setting.');
      },
    });
  }

  private load(): void {
    this.loading = true;
    this.errorMessage = null;

    this.settingService.search(this.filter, this.page, this.pageSize).subscribe({
      next: (result) => {
        this.settings = result.content;
        this.totalElements = result.totalElements;
        this.totalPages = result.totalPages;
        this.loading = false;
      },
      error: (error) => {
        this.loading = false;
        this.errorMessage = error?.error?.message ?? 'Unable to load settings.';
      },
    });
  }
}

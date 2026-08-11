import { Component, OnInit } from '@angular/core';
import { SettingDefinition } from '../../models/setting-import.model';
import { SettingService } from '../../services/setting.service';
import { ToastService } from '../../../../shared/services/toast.service';

@Component({
  selector: 'app-setting-import-export',
  templateUrl: './setting-import-export.component.html',
  styleUrls: ['./setting-import-export.component.scss'],
  standalone: false,
})
export class SettingImportExportComponent implements OnInit {
  exportJson = '';
  exportLoading = true;
  exportError: string | null = null;

  importText = '';
  importing = false;
  importError: string | null = null;

  constructor(
    private readonly settingService: SettingService,
    private readonly toast: ToastService,
  ) {}

  ngOnInit(): void {
    this.loadExport();
  }

  onCopyExport(): void {
    navigator.clipboard
      ?.writeText(this.exportJson)
      .then(() => this.toast.success('Copied to clipboard.'))
      .catch(() => this.toast.error('Unable to copy to clipboard.'));
  }

  onDownloadExport(): void {
    const blob = new Blob([this.exportJson], { type: 'application/json' });
    const url = URL.createObjectURL(blob);
    const link = document.createElement('a');
    link.href = url;
    link.download = 'settings-export.json';
    link.click();
    URL.revokeObjectURL(url);
  }

  onImport(): void {
    this.importError = null;

    let parsed: SettingDefinition[];
    try {
      parsed = JSON.parse(this.importText);
      if (!Array.isArray(parsed)) {
        throw new Error('Expected a JSON array of settings.');
      }
    } catch {
      this.importError = 'That doesn\'t look like valid JSON - paste the array exported above (or a matching one).';
      return;
    }

    this.importing = true;
    this.settingService.importSettings(parsed).subscribe({
      next: (result) => {
        this.importing = false;
        if (result.failed.length > 0) {
          this.toast.error(`${result.failed.length} setting(s) failed: ${result.failed.map((f) => `${f.identifier} (${f.errorMessage})`).join('; ')}`);
        }
        if (result.imported.length > 0) {
          this.toast.success(`${result.imported.length} setting(s) imported.`);
          this.importText = '';
          this.loadExport();
        }
      },
      error: (error) => {
        this.importing = false;
        this.importError = error?.error?.message ?? 'Unable to import settings.';
      },
    });
  }

  private loadExport(): void {
    this.exportLoading = true;
    this.settingService.exportSettings().subscribe({
      next: (items) => {
        this.exportJson = JSON.stringify(items, null, 2);
        this.exportLoading = false;
      },
      error: (error) => {
        this.exportLoading = false;
        this.exportError = error?.error?.message ?? 'Unable to export settings.';
      },
    });
  }
}

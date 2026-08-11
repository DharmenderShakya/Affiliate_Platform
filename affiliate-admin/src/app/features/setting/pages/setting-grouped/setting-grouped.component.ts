import { Component, OnInit } from '@angular/core';
import { SettingGroupWithSettings } from '../../models/setting-group.model';
import { SettingService } from '../../services/setting.service';

@Component({
  selector: 'app-setting-grouped',
  templateUrl: './setting-grouped.component.html',
  styleUrls: ['./setting-grouped.component.scss'],
  standalone: false,
})
export class SettingGroupedComponent implements OnInit {
  groups: SettingGroupWithSettings[] = [];
  loading = true;
  errorMessage: string | null = null;

  constructor(private readonly settingService: SettingService) {}

  ngOnInit(): void {
    this.load();
  }

  get sortedGroups(): SettingGroupWithSettings[] {
    return [...this.groups].sort((a, b) => a.displayOrder - b.displayOrder);
  }

  onGroupSaved(): void {
    this.load();
  }

  private load(): void {
    this.loading = true;
    this.settingService.getGroupedSettings().subscribe({
      next: (groups) => {
        this.groups = groups;
        this.loading = false;
      },
      error: (error) => {
        this.loading = false;
        this.errorMessage = error?.error?.message ?? 'Unable to load settings.';
      },
    });
  }
}

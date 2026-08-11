import { NgModule } from '@angular/core';
import { SharedModule } from '../../shared/shared.module';
import { SettingRoutingModule } from './setting-routing.module';

import { SettingGroupedComponent } from './pages/setting-grouped/setting-grouped.component';
import { SettingListComponent } from './pages/setting-list/setting-list.component';
import { SettingEditorComponent } from './pages/setting-editor/setting-editor.component';
import { SettingGroupsComponent } from './pages/setting-groups/setting-groups.component';
import { SettingImportExportComponent } from './pages/setting-import-export/setting-import-export.component';

import { SettingFilterComponent } from './components/setting-filter/setting-filter.component';
import { SettingTableComponent } from './components/setting-table/setting-table.component';
import { SettingValueFieldComponent } from './components/setting-value-field/setting-value-field.component';
import { SettingGroupCardComponent } from './components/setting-group-card/setting-group-card.component';

@NgModule({
  declarations: [
    SettingGroupedComponent,
    SettingListComponent,
    SettingEditorComponent,
    SettingGroupsComponent,
    SettingImportExportComponent,
    SettingFilterComponent,
    SettingTableComponent,
    SettingValueFieldComponent,
    SettingGroupCardComponent,
  ],
  imports: [SharedModule, SettingRoutingModule],
})
export class SettingModule {}

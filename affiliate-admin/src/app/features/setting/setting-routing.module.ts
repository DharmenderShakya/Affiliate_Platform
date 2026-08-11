import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { SettingGroupedComponent } from './pages/setting-grouped/setting-grouped.component';
import { SettingListComponent } from './pages/setting-list/setting-list.component';
import { SettingEditorComponent } from './pages/setting-editor/setting-editor.component';
import { SettingGroupsComponent } from './pages/setting-groups/setting-groups.component';
import { SettingImportExportComponent } from './pages/setting-import-export/setting-import-export.component';

const routes: Routes = [
  { path: '', component: SettingGroupedComponent },
  { path: 'list', component: SettingListComponent },
  { path: 'add', component: SettingEditorComponent },
  { path: 'groups', component: SettingGroupsComponent },
  { path: 'import-export', component: SettingImportExportComponent },
  { path: ':id/edit', component: SettingEditorComponent },
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule],
})
export class SettingRoutingModule {}

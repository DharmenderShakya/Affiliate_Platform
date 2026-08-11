import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { SeoDashboardComponent } from './pages/seo-dashboard/seo-dashboard.component';
import { SeoEditorComponent } from './pages/seo-editor/seo-editor.component';
import { SeoToolsComponent } from './pages/seo-tools/seo-tools.component';

/**
 * 'tools', 'custom-page/new' and 'record/:metadataId' must stay ahead of the ':entityType/:entityId'
 * catch-all - otherwise Angular would match e.g. 'tools' as an entityType.
 */
const routes: Routes = [
  { path: '', component: SeoDashboardComponent },
  { path: 'tools', component: SeoToolsComponent },
  { path: 'custom-page/new', component: SeoEditorComponent, data: { mode: 'custom-page' } },
  { path: 'record/:metadataId', component: SeoEditorComponent, data: { mode: 'record' } },
  { path: ':entityType/:entityId', component: SeoEditorComponent, data: { mode: 'entity' } },
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule],
})
export class SeoRoutingModule {}

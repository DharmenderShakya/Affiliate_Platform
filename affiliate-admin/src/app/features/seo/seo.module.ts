import { NgModule } from '@angular/core';
import { SharedModule } from '../../shared/shared.module';
import { SeoRoutingModule } from './seo-routing.module';

import { SeoDashboardComponent } from './pages/seo-dashboard/seo-dashboard.component';
import { SeoEditorComponent } from './pages/seo-editor/seo-editor.component';
import { SeoToolsComponent } from './pages/seo-tools/seo-tools.component';

import { SeoEntityTypeSelectorComponent } from './components/seo-entity-type-selector/seo-entity-type-selector.component';
import { SeoEntityPickerComponent } from './components/seo-entity-picker/seo-entity-picker.component';
import { SeoMetadataFormComponent } from './components/seo-metadata-form/seo-metadata-form.component';
import { SeoScorePanelComponent } from './components/seo-score-panel/seo-score-panel.component';

@NgModule({
  declarations: [
    SeoDashboardComponent,
    SeoEditorComponent,
    SeoToolsComponent,
    SeoEntityTypeSelectorComponent,
    SeoEntityPickerComponent,
    SeoMetadataFormComponent,
    SeoScorePanelComponent,
  ],
  imports: [SharedModule, SeoRoutingModule],
})
export class SeoModule {}

import { NgModule } from '@angular/core';
import { SharedModule } from '../../shared/shared.module';
import { PromptTemplateRoutingModule } from './prompt-template-routing.module';

import { PromptTemplateListComponent } from './pages/prompt-template-list/prompt-template-list.component';
import { PromptTemplateAddComponent } from './pages/prompt-template-add/prompt-template-add.component';
import { PromptTemplateEditComponent } from './pages/prompt-template-edit/prompt-template-edit.component';
import { PromptTemplateViewComponent } from './pages/prompt-template-view/prompt-template-view.component';

import { PromptTemplateFilterComponent } from './components/prompt-template-filter/prompt-template-filter.component';
import { PromptTemplateTableComponent } from './components/prompt-template-table/prompt-template-table.component';
import { PromptTemplateFormComponent } from './components/prompt-template-form/prompt-template-form.component';
import { PromptTemplateVersionHistoryComponent } from './components/prompt-template-version-history/prompt-template-version-history.component';
import { PromptPreviewPanelComponent } from './components/prompt-preview-panel/prompt-preview-panel.component';

@NgModule({
  declarations: [
    PromptTemplateListComponent,
    PromptTemplateAddComponent,
    PromptTemplateEditComponent,
    PromptTemplateViewComponent,
    PromptTemplateFilterComponent,
    PromptTemplateTableComponent,
    PromptTemplateFormComponent,
    PromptTemplateVersionHistoryComponent,
    PromptPreviewPanelComponent,
  ],
  imports: [SharedModule, PromptTemplateRoutingModule],
})
export class PromptTemplateModule {}

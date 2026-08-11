import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { PromptTemplateListComponent } from './pages/prompt-template-list/prompt-template-list.component';
import { PromptTemplateAddComponent } from './pages/prompt-template-add/prompt-template-add.component';
import { PromptTemplateEditComponent } from './pages/prompt-template-edit/prompt-template-edit.component';
import { PromptTemplateViewComponent } from './pages/prompt-template-view/prompt-template-view.component';

const routes: Routes = [
  { path: '', component: PromptTemplateListComponent },
  { path: 'add', component: PromptTemplateAddComponent },
  { path: ':id/edit', component: PromptTemplateEditComponent },
  { path: ':id', component: PromptTemplateViewComponent },
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule],
})
export class PromptTemplateRoutingModule {}

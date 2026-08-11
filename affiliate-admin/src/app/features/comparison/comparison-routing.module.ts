import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { ComparisonListComponent } from './pages/comparison-list/comparison-list.component';
import { ComparisonAddComponent } from './pages/comparison-add/comparison-add.component';
import { ComparisonEditComponent } from './pages/comparison-edit/comparison-edit.component';
import { ComparisonViewComponent } from './pages/comparison-view/comparison-view.component';

const routes: Routes = [
  { path: '', component: ComparisonListComponent },
  { path: 'add', component: ComparisonAddComponent },
  { path: ':id/edit', component: ComparisonEditComponent },
  { path: ':id', component: ComparisonViewComponent },
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule],
})
export class ComparisonRoutingModule {}

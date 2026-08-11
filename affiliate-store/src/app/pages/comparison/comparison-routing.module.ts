import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { ComparisonDetailComponent } from './pages/comparison-detail/comparison-detail.component';
import { ComparisonListComponent } from './pages/comparison-list/comparison-list.component';

const routes: Routes = [
  { path: 'comparisons', component: ComparisonListComponent, title: 'Product Comparisons — Affiliate Store' },
  { path: 'comparison/:slug', component: ComparisonDetailComponent },
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule],
})
export class ComparisonRoutingModule {}

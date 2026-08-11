import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { BuyingGuideDetailComponent } from './pages/buying-guide-detail/buying-guide-detail.component';
import { BuyingGuideListComponent } from './pages/buying-guide-list/buying-guide-list.component';

const routes: Routes = [
  { path: 'buying-guides', component: BuyingGuideListComponent, title: 'Buying Guides — Affiliate Store' },
  { path: 'buying-guide/:slug', component: BuyingGuideDetailComponent },
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule],
})
export class BuyingGuideRoutingModule {}

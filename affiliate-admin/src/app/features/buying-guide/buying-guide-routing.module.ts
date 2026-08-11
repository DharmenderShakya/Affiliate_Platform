import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { BuyingGuideListComponent } from './pages/buying-guide-list/buying-guide-list.component';
import { BuyingGuideAddComponent } from './pages/buying-guide-add/buying-guide-add.component';
import { BuyingGuideEditComponent } from './pages/buying-guide-edit/buying-guide-edit.component';
import { BuyingGuideViewComponent } from './pages/buying-guide-view/buying-guide-view.component';

const routes: Routes = [
  { path: '', component: BuyingGuideListComponent },
  { path: 'add', component: BuyingGuideAddComponent },
  { path: ':id/edit', component: BuyingGuideEditComponent },
  { path: ':id', component: BuyingGuideViewComponent },
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule],
})
export class BuyingGuideRoutingModule {}

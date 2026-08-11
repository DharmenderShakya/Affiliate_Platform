import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { BrandListComponent } from './pages/brand-list/brand-list.component';
import { BrandAddComponent } from './pages/brand-add/brand-add.component';
import { BrandEditComponent } from './pages/brand-edit/brand-edit.component';
import { BrandViewComponent } from './pages/brand-view/brand-view.component';

const routes: Routes = [
  { path: '', component: BrandListComponent },
  { path: 'add', component: BrandAddComponent },
  { path: ':id/edit', component: BrandEditComponent },
  { path: ':id', component: BrandViewComponent },
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule],
})
export class BrandRoutingModule {}

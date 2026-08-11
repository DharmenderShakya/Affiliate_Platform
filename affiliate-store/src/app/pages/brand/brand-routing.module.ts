import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { BrandDetailComponent } from './pages/brand-detail/brand-detail.component';
import { BrandListComponent } from './pages/brand-list/brand-list.component';

const routes: Routes = [
  { path: 'brands', component: BrandListComponent, title: 'All Brands — Affiliate Store' },
  { path: 'brand/:slug', component: BrandDetailComponent },
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule],
})
export class BrandRoutingModule {}

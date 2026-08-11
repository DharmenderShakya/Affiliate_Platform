import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { ProductListPageComponent } from './pages/product-list-page/product-list-page.component';

// 'search' used to live here (product-only). Superseded by the global,
// cross-entity Search module — see app-routing.module.ts.
const routes: Routes = [
  { path: 'products', component: ProductListPageComponent, title: 'All Products — Affiliate Store' },
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule],
})
export class ProductListRoutingModule {}

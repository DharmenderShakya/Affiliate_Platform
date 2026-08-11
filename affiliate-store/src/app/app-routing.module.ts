import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { LayoutComponent } from './layout/layout.component';

const routes: Routes = [
  {
    path: '',
    component: LayoutComponent,
    children: [
      {
        path: '',
        loadChildren: () => import('./pages/home/home.module').then((m) => m.HomeModule),
      },
      {
        path: '',
        loadChildren: () => import('./pages/product-list/product-list.module').then((m) => m.ProductListModule),
      },
      {
        path: '',
        loadChildren: () => import('./pages/product-details/product-details.module').then((m) => m.ProductDetailsModule),
      },
      {
        path: '',
        loadChildren: () => import('./pages/brand/brand.module').then((m) => m.BrandModule),
      },
      {
        path: '',
        loadChildren: () => import('./pages/category-page/category-page.module').then((m) => m.CategoryPageModule),
      },
      {
        path: '',
        loadChildren: () => import('./pages/buying-guide/buying-guide.module').then((m) => m.BuyingGuideModule),
      },
      {
        path: '',
        loadChildren: () => import('./pages/comparison/comparison.module').then((m) => m.ComparisonModule),
      },
      {
        path: '',
        loadChildren: () => import('./pages/blog/blog.module').then((m) => m.BlogModule),
      },
      {
        path: '',
        loadChildren: () => import('./search/search.module').then((m) => m.SearchModule),
      },
      {
        path: '',
        loadChildren: () => import('./user-features/user-features.module').then((m) => m.UserFeaturesModule),
      },
      {
        path: '**',
        loadChildren: () => import('./pages/not-found/not-found.module').then((m) => m.NotFoundModule),
      },
    ],
  },
];

@NgModule({
  imports: [RouterModule.forRoot(routes, { scrollPositionRestoration: 'enabled' })],
  exports: [RouterModule],
})
export class AppRoutingModule {}

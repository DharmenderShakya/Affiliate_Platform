import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { authGuard } from '../core/guards/auth.guard';
import { LayoutComponent } from './layout.component';

const routes: Routes = [
  {
    path: '',
    component: LayoutComponent,
    canActivate: [authGuard],
    children: [
           {
        path: '',
        pathMatch: 'full',
        redirectTo: 'dashboard'
      },
      {
        path: 'dashboard',
        loadChildren: () =>
          import('../features/dashboard/dashboard.module')
            .then(m => m.DashboardModule)
      },
      {
        path: 'categories',
        loadChildren: () =>
          import('../features/category/category.module')
            .then(m => m.CategoryModule)
      },
      {
        path: 'brands',
        loadChildren: () =>
          import('../features/brand/brand.module')
            .then(m => m.BrandModule)
      },
      {
        path: 'products',
        loadChildren: () =>
          import('../features/product/product.module')
            .then(m => m.ProductModule)
      },
      {
        path: 'blog',
        loadChildren: () =>
          import('../features/blog/blog.module')
            .then(m => m.BlogModule)
      },
        {
        path: 'seo',
        loadChildren: () =>
          import('../features/seo/seo.module')
            .then(m => m.SeoModule)
      },
      {
        path: 'settings',
        loadChildren: () =>
          import('../features/setting/setting.module')
            .then(m => m.SettingModule)
      },
       {
        path: 'prompt-templates',
        loadChildren: () =>
          import('../features/prompt-template/prompt-template.module')
            .then(m => m.PromptTemplateModule)
      },
       {
        path: 'media',
        loadChildren: () =>
          import('../features/media/media.module')
            .then(m => m.MediaModule)
      },
       {
        path: 'buying-guides',
        loadChildren: () =>
          import('../features/buying-guide/buying-guide.module')
            .then(m => m.BuyingGuideModule)
      },
       {
        path: 'comparisons',
        loadChildren: () =>
          import('../features/comparison/comparison.module')
            .then(m => m.ComparisonModule)
      }
    ]
  }
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule],
})
export class LayoutRoutingModule {}

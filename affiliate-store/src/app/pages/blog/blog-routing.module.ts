import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { BlogCategoryComponent } from './pages/blog-category/blog-category.component';
import { BlogDetailComponent } from './pages/blog-detail/blog-detail.component';
import { BlogListComponent } from './pages/blog-list/blog-list.component';
import { BlogTagComponent } from './pages/blog-tag/blog-tag.component';

const routes: Routes = [
  { path: 'blog', component: BlogListComponent, title: 'Blog — Affiliate Store' },
  { path: 'blog/category/:slug', component: BlogCategoryComponent },
  { path: 'blog/tag/:slug', component: BlogTagComponent },
  { path: 'blog/:slug', component: BlogDetailComponent },
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule],
})
export class BlogRoutingModule {}

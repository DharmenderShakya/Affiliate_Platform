import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { BlogListComponent } from './pages/blog-list/blog-list.component';
import { BlogAddComponent } from './pages/blog-add/blog-add.component';
import { BlogEditComponent } from './pages/blog-edit/blog-edit.component';
import { BlogViewComponent } from './pages/blog-view/blog-view.component';

const routes: Routes = [
  { path: '', component: BlogListComponent },
  { path: 'add', component: BlogAddComponent },
  { path: ':id/edit', component: BlogEditComponent },
  { path: ':id', component: BlogViewComponent },
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule],
})
export class BlogRoutingModule {}

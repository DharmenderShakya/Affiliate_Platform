import { NgModule } from '@angular/core';
import { SharedModule } from '../../shared/shared.module';
import { BlogRoutingModule } from './blog-routing.module';

import { BlogListComponent } from './pages/blog-list/blog-list.component';
import { BlogAddComponent } from './pages/blog-add/blog-add.component';
import { BlogEditComponent } from './pages/blog-edit/blog-edit.component';
import { BlogViewComponent } from './pages/blog-view/blog-view.component';

import { BlogFormComponent } from './components/blog-form/blog-form.component';
import { BlogTableComponent } from './components/blog-table/blog-table.component';
import { BlogFilterComponent } from './components/blog-filter/blog-filter.component';

@NgModule({
  declarations: [
    BlogListComponent,
    BlogAddComponent,
    BlogEditComponent,
    BlogViewComponent,
    BlogFormComponent,
    BlogTableComponent,
    BlogFilterComponent,
  ],
  imports: [SharedModule, BlogRoutingModule],
})
export class BlogModule {}

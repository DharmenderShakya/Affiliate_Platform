import { NgModule } from '@angular/core';
import { SharedModule } from '../../shared/shared.module';
import { CategoryRoutingModule } from './category-routing.module';

import { CategoryListComponent } from './pages/category-list/category-list.component';
import { CategoryAddComponent } from './pages/category-add/category-add.component';
import { CategoryEditComponent } from './pages/category-edit/category-edit.component';
import { CategoryViewComponent } from './pages/category-view/category-view.component';

import { CategoryFormComponent } from './components/category-form/category-form.component';
import { CategoryTableComponent } from './components/category-table/category-table.component';
import { CategoryFilterComponent } from './components/category-filter/category-filter.component';

@NgModule({
  declarations: [
    CategoryListComponent,
    CategoryAddComponent,
    CategoryEditComponent,
    CategoryViewComponent,
    CategoryFormComponent,
    CategoryTableComponent,
    CategoryFilterComponent,
  ],
  imports: [SharedModule, CategoryRoutingModule],
})
export class CategoryModule {}

import { NgModule } from '@angular/core';
import { SharedModule } from '../../shared/shared.module';
import { BrandRoutingModule } from './brand-routing.module';

import { BrandListComponent } from './pages/brand-list/brand-list.component';
import { BrandAddComponent } from './pages/brand-add/brand-add.component';
import { BrandEditComponent } from './pages/brand-edit/brand-edit.component';
import { BrandViewComponent } from './pages/brand-view/brand-view.component';

import { BrandFormComponent } from './components/brand-form/brand-form.component';
import { BrandTableComponent } from './components/brand-table/brand-table.component';
import { BrandFilterComponent } from './components/brand-filter/brand-filter.component';

@NgModule({
  declarations: [
    BrandListComponent,
    BrandAddComponent,
    BrandEditComponent,
    BrandViewComponent,
    BrandFormComponent,
    BrandTableComponent,
    BrandFilterComponent,
  ],
  imports: [SharedModule, BrandRoutingModule],
})
export class BrandModule {}

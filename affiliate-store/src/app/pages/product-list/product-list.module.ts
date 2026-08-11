import { NgModule } from '@angular/core';
import { SharedModule } from '../../shared/shared.module';
import { AppliedFilterChipsComponent } from './components/applied-filter-chips/applied-filter-chips.component';
import { AvailabilityFilterComponent } from './components/availability-filter/availability-filter.component';
import { BrandFilterComponent } from './components/brand-filter/brand-filter.component';
import { CategoryFilterComponent } from './components/category-filter/category-filter.component';
import { ClearFiltersComponent } from './components/clear-filters/clear-filters.component';
import { PriceFilterComponent } from './components/price-filter/price-filter.component';
import { ProductCardComponent } from './components/product-card/product-card.component';
import { ProductCatalogComponent } from './components/product-catalog/product-catalog.component';
import { ProductFilterSidebarComponent } from './components/product-filter-sidebar/product-filter-sidebar.component';
import { ProductGridComponent } from './components/product-grid/product-grid.component';
import { ProductToolbarComponent } from './components/product-toolbar/product-toolbar.component';
import { RatingFilterComponent } from './components/rating-filter/rating-filter.component';
import { SearchBarComponent } from './components/search-bar/search-bar.component';
import { SortDropdownComponent } from './components/sort-dropdown/sort-dropdown.component';
import { ProductListPageComponent } from './pages/product-list-page/product-list-page.component';
import { ProductListRoutingModule } from './product-list-routing.module';

@NgModule({
  declarations: [
    ProductListPageComponent,
    ProductCatalogComponent,
    ProductGridComponent,
    ProductCardComponent,
    ProductToolbarComponent,
    ProductFilterSidebarComponent,
    CategoryFilterComponent,
    BrandFilterComponent,
    PriceFilterComponent,
    RatingFilterComponent,
    AvailabilityFilterComponent,
    AppliedFilterChipsComponent,
    ClearFiltersComponent,
    SortDropdownComponent,
    SearchBarComponent,
  ],
  imports: [SharedModule, ProductListRoutingModule],
  exports: [
    ProductCardComponent,
    ProductGridComponent,
    CategoryFilterComponent,
    BrandFilterComponent,
    PriceFilterComponent,
    RatingFilterComponent,
    AvailabilityFilterComponent,
  ],
})
export class ProductListModule {}

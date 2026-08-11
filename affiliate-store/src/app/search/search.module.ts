import { NgModule } from '@angular/core';
import { SharedModule } from '../shared/shared.module';
import { BlogModule } from '../pages/blog/blog.module';
import { BrandModule } from '../pages/brand/brand.module';
import { BuyingGuideModule } from '../pages/buying-guide/buying-guide.module';
import { ComparisonModule } from '../pages/comparison/comparison.module';
import { ProductListModule } from '../pages/product-list/product-list.module';
import { SearchEmptyComponent } from './components/search-empty/search-empty.component';
import { SearchFilterPanelComponent } from './components/search-filter-panel/search-filter-panel.component';
import { SearchFiltersComponent } from './components/search-filters/search-filters.component';
import { SearchResultGroupsComponent } from './components/search-results/search-result-groups.component';
import { SearchSortComponent } from './components/search-sort/search-sort.component';
import { SearchResultsComponent } from './pages/search-results/search-results.component';
import { SearchRoutingModule } from './search-routing.module';

/**
 * Lazy-loaded /search results page. Reuses the existing Product/Blog/
 * Buying Guide/Comparison/Brand feature modules' exported cards and filter
 * atoms (see each module's `exports` array) instead of duplicating them —
 * that's also why this module pulls those four feature modules in as
 * imports, even though they're independently lazy-routed elsewhere too.
 */
@NgModule({
  declarations: [
    SearchResultsComponent,
    SearchFiltersComponent,
    SearchFilterPanelComponent,
    SearchSortComponent,
    SearchEmptyComponent,
    SearchResultGroupsComponent,
  ],
  imports: [SharedModule, SearchRoutingModule, ProductListModule, BlogModule, BuyingGuideModule, ComparisonModule, BrandModule],
})
export class SearchModule {}

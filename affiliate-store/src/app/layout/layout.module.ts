import { NgModule } from '@angular/core';
import { SharedModule } from '../shared/shared.module';
import { GlobalSearchComponent } from '../search/components/global-search/global-search.component';
import { SearchSuggestionsComponent } from '../search/components/search-suggestions/search-suggestions.component';
import { FooterComponent } from './footer/footer.component';
import { HeaderComponent } from './header/header.component';
import { LayoutComponent } from './layout.component';
import { NavComponent } from './nav/nav.component';

/**
 * The site chrome (header, responsive nav, search, footer) wrapped around
 * every routed page via LayoutComponent. Imported once in AppModule.
 *
 * GlobalSearchComponent/SearchSuggestionsComponent (the header search box)
 * are declared here rather than in the lazy-loaded SearchModule — the
 * header is always eagerly rendered, so the search box has to be too. The
 * heavier /search results page (filters, sort, pagination) stays lazy.
 */
@NgModule({
  declarations: [LayoutComponent, HeaderComponent, FooterComponent, NavComponent, GlobalSearchComponent, SearchSuggestionsComponent],
  imports: [SharedModule],
  exports: [LayoutComponent, GlobalSearchComponent],
})
export class LayoutModule {}

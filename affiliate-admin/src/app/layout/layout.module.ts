import { NgModule } from '@angular/core';
import { SharedModule } from '../shared/shared.module';
import { FooterComponent } from './footer/footer.component';
import { HeaderComponent } from './header/header.component';
import { LayoutComponent } from './layout.component';
import { NavComponent } from './nav/nav.component';
import { SearchBarComponent } from './search-bar/search-bar.component';
import { LayoutRoutingModule } from './layout-routing.module';

/**
 * The site chrome (header, responsive nav, search, footer) wrapped around
 * every routed page via LayoutComponent. Imported once in AppModule.
 */
@NgModule({
  declarations: [LayoutComponent, HeaderComponent, FooterComponent, NavComponent, SearchBarComponent],
  imports: [SharedModule,LayoutRoutingModule],
  exports: [LayoutComponent],
})
export class LayoutModule {}

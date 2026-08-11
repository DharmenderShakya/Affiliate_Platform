import { NgModule } from '@angular/core';
import { SharedModule } from '../shared/shared.module';
import { ProductListModule } from '../pages/product-list/product-list.module';
import { CompareTableComponent } from './components/compare-table/compare-table.component';
import { ComparePageComponent } from './pages/compare/compare-page.component';
import { RecentlyViewedPageComponent } from './pages/recently-viewed/recently-viewed-page.component';
import { WishlistPageComponent } from './pages/wishlist/wishlist-page.component';
import { UserFeaturesRoutingModule } from './user-features-routing.module';

/**
 * Lazy-loaded Wishlist/Compare/Recently-Viewed pages. Reuses
 * ProductCardComponent/ProductGridComponent (exported from ProductListModule,
 * see Phase 10) for listing product grids instead of duplicating a card.
 * WishlistButtonComponent/CompareButtonComponent/ShareButtonsComponent
 * come from SharedModule, not this module — see their own doc comments for
 * why (avoids a circular module dependency with ProductDetailsModule).
 */
@NgModule({
  declarations: [WishlistPageComponent, ComparePageComponent, RecentlyViewedPageComponent, CompareTableComponent],
  imports: [SharedModule, ProductListModule, UserFeaturesRoutingModule],
})
export class UserFeaturesModule {}

import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { ComparePageComponent } from './pages/compare/compare-page.component';
import { RecentlyViewedPageComponent } from './pages/recently-viewed/recently-viewed-page.component';
import { WishlistPageComponent } from './pages/wishlist/wishlist-page.component';

const routes: Routes = [
  { path: 'wishlist', component: WishlistPageComponent, title: 'Wishlist — Affiliate Store' },
  { path: 'compare', component: ComparePageComponent, title: 'Compare Products — Affiliate Store' },
  { path: 'recently-viewed', component: RecentlyViewedPageComponent, title: 'Recently Viewed — Affiliate Store' },
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule],
})
export class UserFeaturesRoutingModule {}

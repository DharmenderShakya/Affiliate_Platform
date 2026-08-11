import { NgModule } from '@angular/core';
import { SharedModule } from '../../shared/shared.module';
import { BuyingGuidesComponent } from './components/buying-guides/buying-guides.component';
import { ComparisonSectionComponent } from './components/comparison-section/comparison-section.component';
import { FeaturedCategoriesComponent } from './components/featured-categories/featured-categories.component';
import { FeaturedProductsComponent } from './components/featured-products/featured-products.component';
import { HeroBannerComponent } from './components/hero-banner/hero-banner.component';
import { LatestBlogsComponent } from './components/latest-blogs/latest-blogs.component';
import { PopularBrandsComponent } from './components/popular-brands/popular-brands.component';
import { ProductCardComponent } from './components/product-card/product-card.component';
import { SectionHeaderComponent } from './components/section-header/section-header.component';
import { TopCategoriesComponent } from './components/top-categories/top-categories.component';
import { TrendingProductsComponent } from './components/trending-products/trending-products.component';
import { HomeRoutingModule } from './home-routing.module';
import { HomeComponent } from './home.component';

@NgModule({
  declarations: [
    HomeComponent,
    HeroBannerComponent,
    FeaturedCategoriesComponent,
    FeaturedProductsComponent,
    TrendingProductsComponent,
    TopCategoriesComponent,
    PopularBrandsComponent,
    LatestBlogsComponent,
    BuyingGuidesComponent,
    ComparisonSectionComponent,
    ProductCardComponent,
    SectionHeaderComponent,
  ],
  imports: [SharedModule, HomeRoutingModule],
})
export class HomeModule {}

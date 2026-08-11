import { NgModule } from '@angular/core';
import { SharedModule } from '../../shared/shared.module';
import { AvailabilityFilterComponent } from './components/availability-filter/availability-filter.component';
import { BrandFilterComponent } from './components/brand-filter/brand-filter.component';
import { BuyingGuidesComponent } from './components/buying-guides/buying-guides.component';
import { ComparisonSectionComponent } from './components/comparison-section/comparison-section.component';
import { FaqComponent } from './components/faq/faq.component';
import { FeaturedProductsComponent } from './components/featured-products/featured-products.component';
import { FilterSidebarComponent } from './components/filter-sidebar/filter-sidebar.component';
import { HeroBannerComponent } from './components/hero-banner/hero-banner.component';
import { LatestBlogsComponent } from './components/latest-blogs/latest-blogs.component';
import { PopularBrandsComponent } from './components/popular-brands/popular-brands.component';
import { PriceFilterComponent } from './components/price-filter/price-filter.component';
import { ProductGridComponent } from './components/product-grid/product-grid.component';
import { RatingFilterComponent } from './components/rating-filter/rating-filter.component';
import { SeoContentComponent } from './components/seo-content/seo-content.component';
import { SubcategoryFilterComponent } from './components/subcategory-filter/subcategory-filter.component';
import { TopCategoriesComponent } from './components/top-categories/top-categories.component';
import { TrendingProductsComponent } from './components/trending-products/trending-products.component';
import { CategoryDetailComponent } from './pages/category-detail/category-detail.component';
import { CategoryPageRoutingModule } from './category-page-routing.module';

@NgModule({
  declarations: [
    CategoryDetailComponent,
    HeroBannerComponent,
    FeaturedProductsComponent,
    TrendingProductsComponent,
    TopCategoriesComponent,
    PopularBrandsComponent,
    LatestBlogsComponent,
    BuyingGuidesComponent,
    ComparisonSectionComponent,
    ProductGridComponent,
    FilterSidebarComponent,
    BrandFilterComponent,
    PriceFilterComponent,
    RatingFilterComponent,
    AvailabilityFilterComponent,
    SubcategoryFilterComponent,
    SeoContentComponent,
    FaqComponent,
  ],
  imports: [SharedModule, CategoryPageRoutingModule],
})
export class CategoryPageModule {}

import { NgModule } from '@angular/core';
import { SharedModule } from '../../shared/shared.module';
import { BrandBlogsComponent } from './components/brand-blogs/brand-blogs.component';
import { BrandBuyingGuidesComponent } from './components/brand-buying-guides/brand-buying-guides.component';
import { BrandCardComponent } from './components/brand-card/brand-card.component';
import { BrandCategoriesComponent } from './components/brand-categories/brand-categories.component';
import { BrandComparisonsComponent } from './components/brand-comparisons/brand-comparisons.component';
import { BrandCustomerReviewsComponent } from './components/brand-customer-reviews/brand-customer-reviews.component';
import { BrandExpertVerdictComponent } from './components/brand-expert-verdict/brand-expert-verdict.component';
import { BrandFaqComponent } from './components/brand-faq/brand-faq.component';
import { BrandHeroBannerComponent } from './components/brand-hero-banner/brand-hero-banner.component';
import { BrandInformationComponent } from './components/brand-information/brand-information.component';
import { BrandReviewsSectionComponent } from './components/brand-reviews-section/brand-reviews-section.component';
import { BrandStatisticsComponent } from './components/brand-statistics/brand-statistics.component';
import { ProductGridComponent } from './components/product-grid/product-grid.component';
import { ProductRailComponent } from './components/product-rail/product-rail.component';
import { RelatedBrandsComponent } from './components/related-brands/related-brands.component';
import { BrandDetailComponent } from './pages/brand-detail/brand-detail.component';
import { BrandListComponent } from './pages/brand-list/brand-list.component';
import { BrandRoutingModule } from './brand-routing.module';

@NgModule({
  declarations: [
    BrandListComponent,
    BrandDetailComponent,
    BrandHeroBannerComponent,
    BrandInformationComponent,
    BrandStatisticsComponent,
    ProductRailComponent,
    ProductGridComponent,
    BrandCategoriesComponent,
    BrandBuyingGuidesComponent,
    BrandComparisonsComponent,
    BrandBlogsComponent,
    RelatedBrandsComponent,
    BrandCardComponent,
    BrandExpertVerdictComponent,
    BrandReviewsSectionComponent,
    BrandCustomerReviewsComponent,
    BrandFaqComponent,
  ],
  imports: [SharedModule, BrandRoutingModule],
  exports: [BrandCardComponent],
})
export class BrandModule {}

import { NgModule } from '@angular/core';
import { SharedModule } from '../../shared/shared.module';
import { AffiliatePurchaseBoxComponent } from './components/affiliate-purchase-box/affiliate-purchase-box.component';
import { CustomerReviewsComponent } from './components/customer-reviews/customer-reviews.component';
import { ExpertVerdictComponent } from './components/expert-verdict/expert-verdict.component';
import { ImageZoomComponent } from './components/image-zoom/image-zoom.component';
import { PriceCardComponent } from './components/price-card/price-card.component';
import { ProductFeaturesComponent } from './components/product-features/product-features.component';
import { ProductGalleryComponent } from './components/product-gallery/product-gallery.component';
import { ProductSummaryComponent } from './components/product-summary/product-summary.component';
import { RatingBreakdownComponent } from './components/rating-breakdown/rating-breakdown.component';
import { RecentlyViewedComponent } from './components/recently-viewed/recently-viewed.component';
import { RelatedProductsComponent } from './components/related-products/related-products.component';
import { SpecificationsTableComponent } from './components/specifications-table/specifications-table.component';
import { StickyAffiliateSidebarComponent } from './components/sticky-affiliate-sidebar/sticky-affiliate-sidebar.component';
import { ThumbnailGalleryComponent } from './components/thumbnail-gallery/thumbnail-gallery.component';
import { ProductDetailPageComponent } from './pages/product-detail-page/product-detail-page.component';
import { ProductDetailsRoutingModule } from './product-details-routing.module';

@NgModule({
  declarations: [
    ProductDetailPageComponent,
    ProductGalleryComponent,
    ThumbnailGalleryComponent,
    ImageZoomComponent,
    ProductSummaryComponent,
    PriceCardComponent,
    StickyAffiliateSidebarComponent,
    AffiliatePurchaseBoxComponent,
    ProductFeaturesComponent,
    SpecificationsTableComponent,
    RatingBreakdownComponent,
    ExpertVerdictComponent,
    CustomerReviewsComponent,
    RelatedProductsComponent,
    RecentlyViewedComponent,
  ],
  imports: [SharedModule, ProductDetailsRoutingModule],
})
export class ProductDetailsModule {}

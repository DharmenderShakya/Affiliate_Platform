import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { BreadcrumbComponent } from './components/breadcrumb/breadcrumb.component';
import { CompareButtonComponent } from './components/compare-button/compare-button.component';
import { ConsListComponent } from './components/cons-list/cons-list.component';
import { ContentCardComponent } from './components/content-card/content-card.component';
import { EmptyStateComponent } from './components/empty-state/empty-state.component';
import { FaqAccordionComponent } from './components/faq-accordion/faq-accordion.component';
import { LoadingComponent } from './components/loading/loading.component';
import { NewsletterComponent } from './components/newsletter/newsletter.component';
import { PaginationComponent } from './components/pagination/pagination.component';
import { ProductCardCompactComponent } from './components/product-card-compact/product-card-compact.component';
import { ProsListComponent } from './components/pros-list/pros-list.component';
import { RatingCardComponent } from './components/rating-card/rating-card.component';
import { ReviewCardComponent } from './components/review-card/review-card.component';
import { ShareButtonsComponent } from './components/share-buttons/share-buttons.component';
import { WishlistButtonComponent } from './components/wishlist-button/wishlist-button.component';

/**
 * Reusable, presentation-only building blocks shared across feature modules.
 * Import into any feature module that needs them — never import CoreModule here.
 */
@NgModule({
  declarations: [
    BreadcrumbComponent,
    LoadingComponent,
    EmptyStateComponent,
    NewsletterComponent,
    PaginationComponent,
    ContentCardComponent,
    ProsListComponent,
    ConsListComponent,
    ReviewCardComponent,
    FaqAccordionComponent,
    ProductCardCompactComponent,
    RatingCardComponent,
    ShareButtonsComponent,
    WishlistButtonComponent,
    CompareButtonComponent,
  ],
  imports: [CommonModule, FormsModule, ReactiveFormsModule, RouterModule],
  exports: [
    CommonModule,
    FormsModule,
    ReactiveFormsModule,
    RouterModule,
    BreadcrumbComponent,
    LoadingComponent,
    EmptyStateComponent,
    NewsletterComponent,
    PaginationComponent,
    ContentCardComponent,
    ProsListComponent,
    ConsListComponent,
    ReviewCardComponent,
    FaqAccordionComponent,
    ProductCardCompactComponent,
    RatingCardComponent,
    ShareButtonsComponent,
    WishlistButtonComponent,
    CompareButtonComponent,
  ],
})
export class SharedModule {}

import { NgModule } from '@angular/core';
import { SharedModule } from '../../shared/shared.module';
import { BuyingGuideRoutingModule } from './buying-guide-routing.module';

import { BuyingGuideListComponent } from './pages/buying-guide-list/buying-guide-list.component';
import { BuyingGuideAddComponent } from './pages/buying-guide-add/buying-guide-add.component';
import { BuyingGuideEditComponent } from './pages/buying-guide-edit/buying-guide-edit.component';
import { BuyingGuideViewComponent } from './pages/buying-guide-view/buying-guide-view.component';

import { BuyingGuideFormComponent } from './components/buying-guide-form/buying-guide-form.component';
import { BuyingGuideTableComponent } from './components/buying-guide-table/buying-guide-table.component';
import { BuyingGuideFilterComponent } from './components/buying-guide-filter/buying-guide-filter.component';
import { BuyingGuideProductsComponent } from './components/buying-guide-products/buying-guide-products.component';
import { BuyingGuideSectionsComponent } from './components/buying-guide-sections/buying-guide-sections.component';
import { BuyingGuideStatusBadgeComponent } from './components/buying-guide-status-badge/buying-guide-status-badge.component';
import { BuyingGuideSeoTabComponent } from './components/buying-guide-seo-tab/buying-guide-seo-tab.component';
import { BuyingGuidePublishingTabComponent } from './components/buying-guide-publishing-tab/buying-guide-publishing-tab.component';
import { BuyingGuidePreviewDialogComponent } from './components/buying-guide-preview-dialog/buying-guide-preview-dialog.component';

@NgModule({
  declarations: [
    BuyingGuideListComponent,
    BuyingGuideAddComponent,
    BuyingGuideEditComponent,
    BuyingGuideViewComponent,
    BuyingGuideFormComponent,
    BuyingGuideTableComponent,
    BuyingGuideFilterComponent,
    BuyingGuideProductsComponent,
    BuyingGuideSectionsComponent,
    BuyingGuideStatusBadgeComponent,
    BuyingGuideSeoTabComponent,
    BuyingGuidePublishingTabComponent,
    BuyingGuidePreviewDialogComponent,
  ],
  imports: [SharedModule, BuyingGuideRoutingModule],
})
export class BuyingGuideModule {}

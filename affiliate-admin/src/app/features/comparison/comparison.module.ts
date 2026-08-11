import { NgModule } from '@angular/core';
import { SharedModule } from '../../shared/shared.module';
import { ComparisonRoutingModule } from './comparison-routing.module';

import { ComparisonListComponent } from './pages/comparison-list/comparison-list.component';
import { ComparisonAddComponent } from './pages/comparison-add/comparison-add.component';
import { ComparisonEditComponent } from './pages/comparison-edit/comparison-edit.component';
import { ComparisonViewComponent } from './pages/comparison-view/comparison-view.component';

import { ComparisonFormComponent } from './components/comparison-form/comparison-form.component';
import { ComparisonListTableComponent } from './components/comparison-list-table/comparison-list-table.component';
import { ComparisonFilterComponent } from './components/comparison-filter/comparison-filter.component';
import { ComparisonProductSelectorComponent } from './components/comparison-product-selector/comparison-product-selector.component';
import { ComparisonTableComponent } from './components/comparison-table/comparison-table.component';
import { ComparisonScoreCardComponent } from './components/comparison-score-card/comparison-score-card.component';
import { ComparisonWinnerCardComponent } from './components/comparison-winner-card/comparison-winner-card.component';
import { ComparisonSeoTabComponent } from './components/comparison-seo-tab/comparison-seo-tab.component';
import { ComparisonPublishingTabComponent } from './components/comparison-publishing-tab/comparison-publishing-tab.component';
import { ComparisonPreviewDialogComponent } from './components/comparison-preview-dialog/comparison-preview-dialog.component';
import { ComparisonStatusBadgeComponent } from './components/comparison-status-badge/comparison-status-badge.component';

@NgModule({
  declarations: [
    ComparisonListComponent,
    ComparisonAddComponent,
    ComparisonEditComponent,
    ComparisonViewComponent,
    ComparisonFormComponent,
    ComparisonListTableComponent,
    ComparisonFilterComponent,
    ComparisonProductSelectorComponent,
    ComparisonTableComponent,
    ComparisonScoreCardComponent,
    ComparisonWinnerCardComponent,
    ComparisonSeoTabComponent,
    ComparisonPublishingTabComponent,
    ComparisonPreviewDialogComponent,
    ComparisonStatusBadgeComponent,
  ],
  imports: [SharedModule, ComparisonRoutingModule],
})
export class ComparisonModule {}

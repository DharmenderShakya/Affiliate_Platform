import { NgModule } from '@angular/core';
import { SharedModule } from '../../shared/shared.module';
import { ComparisonCardComponent } from './components/comparison-card/comparison-card.component';
import { ComparisonFaqComponent } from './components/comparison-faq/comparison-faq.component';
import { ComparisonHeroComponent } from './components/comparison-hero/comparison-hero.component';
import { ComparisonProsConsComponent } from './components/comparison-pros-cons/comparison-pros-cons.component';
import { ComparisonScoreComponent } from './components/comparison-score/comparison-score.component';
import { ComparisonTableComponent } from './components/comparison-table/comparison-table.component';
import { ComparisonWinnerComponent } from './components/comparison-winner/comparison-winner.component';
import { RelatedComparisonsComponent } from './components/related-comparisons/related-comparisons.component';
import { ComparisonDetailComponent } from './pages/comparison-detail/comparison-detail.component';
import { ComparisonListComponent } from './pages/comparison-list/comparison-list.component';
import { ComparisonRoutingModule } from './comparison-routing.module';

@NgModule({
  declarations: [
    ComparisonListComponent,
    ComparisonDetailComponent,
    ComparisonCardComponent,
    ComparisonHeroComponent,
    ComparisonTableComponent,
    ComparisonScoreComponent,
    ComparisonWinnerComponent,
    ComparisonProsConsComponent,
    ComparisonFaqComponent,
    RelatedComparisonsComponent,
  ],
  imports: [SharedModule, ComparisonRoutingModule],
  exports: [ComparisonCardComponent],
})
export class ComparisonModule {}

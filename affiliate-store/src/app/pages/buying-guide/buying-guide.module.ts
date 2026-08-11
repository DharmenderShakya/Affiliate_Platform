import { NgModule } from '@angular/core';
import { SharedModule } from '../../shared/shared.module';
import { BuyingGuideCardComponent } from './components/buying-guide-card/buying-guide-card.component';
import { BuyingGuideComparisonComponent } from './components/buying-guide-comparison/buying-guide-comparison.component';
import { BuyingGuideFactorsComponent } from './components/buying-guide-factors/buying-guide-factors.component';
import { BuyingGuideFaqComponent } from './components/buying-guide-faq/buying-guide-faq.component';
import { BuyingGuideHeroComponent } from './components/buying-guide-hero/buying-guide-hero.component';
import { BuyingGuideProductComponent } from './components/buying-guide-product/buying-guide-product.component';
import { BuyingGuideRankingComponent } from './components/buying-guide-ranking/buying-guide-ranking.component';
import { BuyingGuideVerdictComponent } from './components/buying-guide-verdict/buying-guide-verdict.component';
import { RelatedBuyingGuidesComponent } from './components/related-buying-guides/related-buying-guides.component';
import { BuyingGuideDetailComponent } from './pages/buying-guide-detail/buying-guide-detail.component';
import { BuyingGuideListComponent } from './pages/buying-guide-list/buying-guide-list.component';
import { BuyingGuideRoutingModule } from './buying-guide-routing.module';

@NgModule({
  declarations: [
    BuyingGuideListComponent,
    BuyingGuideDetailComponent,
    BuyingGuideCardComponent,
    BuyingGuideHeroComponent,
    BuyingGuideProductComponent,
    BuyingGuideRankingComponent,
    BuyingGuideFactorsComponent,
    BuyingGuideComparisonComponent,
    BuyingGuideFaqComponent,
    BuyingGuideVerdictComponent,
    RelatedBuyingGuidesComponent,
  ],
  imports: [SharedModule, BuyingGuideRoutingModule],
  exports: [BuyingGuideCardComponent],
})
export class BuyingGuideModule {}

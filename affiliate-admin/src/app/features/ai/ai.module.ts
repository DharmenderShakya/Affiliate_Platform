import { NgModule } from '@angular/core';
import { SharedModule } from '../../shared/shared.module';
import { AiRoutingModule } from './ai-routing.module';

import { AiDashboardComponent } from './pages/ai-dashboard/ai-dashboard.component';
import { AiGenerateComponent } from './pages/ai-generate/ai-generate.component';
import { AiHistoryComponent } from './pages/ai-history/ai-history.component';
import { AiProvidersComponent } from './pages/ai-providers/ai-providers.component';
import { AiReportsComponent } from './pages/ai-reports/ai-reports.component';

import { AiStatusBadgeComponent } from './components/ai-status-badge/ai-status-badge.component';
import { AiHistoryFilterComponent } from './components/ai-history-filter/ai-history-filter.component';
import { AiHistoryTableComponent } from './components/ai-history-table/ai-history-table.component';
import { AiGenerationDetailDialogComponent } from './components/ai-generation-detail-dialog/ai-generation-detail-dialog.component';
import { AiProviderCardComponent } from './components/ai-provider-card/ai-provider-card.component';
import { AiGenerateContentFormComponent } from './components/ai-generate-content-form/ai-generate-content-form.component';

@NgModule({
  declarations: [
    AiDashboardComponent,
    AiGenerateComponent,
    AiHistoryComponent,
    AiProvidersComponent,
    AiReportsComponent,
    AiStatusBadgeComponent,
    AiHistoryFilterComponent,
    AiHistoryTableComponent,
    AiGenerationDetailDialogComponent,
    AiProviderCardComponent,
    AiGenerateContentFormComponent,
  ],
  imports: [SharedModule, AiRoutingModule],
})
export class AiModule {}

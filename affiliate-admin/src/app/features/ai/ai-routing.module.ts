import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { AiDashboardComponent } from './pages/ai-dashboard/ai-dashboard.component';
import { AiGenerateComponent } from './pages/ai-generate/ai-generate.component';
import { AiHistoryComponent } from './pages/ai-history/ai-history.component';
import { AiProvidersComponent } from './pages/ai-providers/ai-providers.component';
import { AiReportsComponent } from './pages/ai-reports/ai-reports.component';

const routes: Routes = [
  { path: '', component: AiDashboardComponent },
  { path: 'generate', component: AiGenerateComponent },
  { path: 'history', component: AiHistoryComponent },
  { path: 'providers', component: AiProvidersComponent },
  { path: 'reports', component: AiReportsComponent },
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule],
})
export class AiRoutingModule {}

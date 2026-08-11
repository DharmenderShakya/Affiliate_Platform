import { Component, OnInit } from '@angular/core';
import { AiUsageStatistics } from '../../models/ai-usage-statistics.model';
import { AI_CONTENT_TYPE_LABELS } from '../../models/ai-generation-request.model';
import { AiService } from '../../services/ai.service';

@Component({
  selector: 'app-ai-dashboard',
  templateUrl: './ai-dashboard.component.html',
  styleUrls: ['./ai-dashboard.component.scss'],
  standalone: false,
})
export class AiDashboardComponent implements OnInit {
  statistics: AiUsageStatistics | null = null;
  loading = true;
  errorMessage: string | null = null;

  readonly contentTypeLabels = AI_CONTENT_TYPE_LABELS;

  constructor(private readonly aiService: AiService) {}

  ngOnInit(): void {
    this.aiService.getStatistics().subscribe({
      next: (statistics) => {
        this.statistics = statistics;
        this.loading = false;
      },
      error: (error) => {
        this.loading = false;
        this.errorMessage = error?.error?.message ?? 'Unable to load AI usage statistics.';
      },
    });
  }
}

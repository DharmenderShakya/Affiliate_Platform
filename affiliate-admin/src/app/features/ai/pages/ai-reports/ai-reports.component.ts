import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup } from '@angular/forms';
import { AI_CONTENT_TYPE_LABELS } from '../../models/ai-generation-request.model';
import { TokenUsageReport, TokenUsageReportFilter, DEFAULT_TOKEN_USAGE_REPORT_FILTER } from '../../models/ai-token-usage-report.model';
import { AiProvider } from '../../models/ai-provider.model';
import { AiService } from '../../services/ai.service';

@Component({
  selector: 'app-ai-reports',
  templateUrl: './ai-reports.component.html',
  styleUrls: ['./ai-reports.component.scss'],
  standalone: false,
})
export class AiReportsComponent implements OnInit {
  readonly form: FormGroup;
  readonly contentTypeLabels = AI_CONTENT_TYPE_LABELS;
  readonly contentTypeOptions = Object.entries(AI_CONTENT_TYPE_LABELS).map(([value, label]) => ({ value, label }));

  providerOptions: AiProvider[] = [];
  report: TokenUsageReport | null = null;
  loading = true;
  errorMessage: string | null = null;

  constructor(
    private readonly fb: FormBuilder,
    private readonly aiService: AiService,
  ) {
    this.form = this.fb.nonNullable.group({ ...DEFAULT_TOKEN_USAGE_REPORT_FILTER });
  }

  ngOnInit(): void {
    this.aiService.getProviders().subscribe({
      next: (providers) => (this.providerOptions = providers),
      error: () => undefined,
    });
    this.load();
  }

  onApplyFilter(): void {
    this.load();
  }

  onClearFilter(): void {
    this.form.reset({ ...DEFAULT_TOKEN_USAGE_REPORT_FILTER });
    this.load();
  }

  private load(): void {
    this.loading = true;
    this.errorMessage = null;
    const filter = this.form.getRawValue() as TokenUsageReportFilter;

    this.aiService.getTokenUsageReport(filter).subscribe({
      next: (report) => {
        this.report = report;
        this.loading = false;
      },
      error: (error) => {
        this.loading = false;
        this.errorMessage = error?.error?.message ?? 'Unable to load the token usage report.';
      },
    });
  }
}

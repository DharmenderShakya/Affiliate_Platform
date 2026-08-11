import { Component, OnInit } from '@angular/core';
import { AiGenerationRequest } from '../../models/ai-generation-request.model';
import { AiHistoryFilter, DEFAULT_AI_HISTORY_FILTER } from '../../models/ai-history-filter.model';
import { AiProvider } from '../../models/ai-provider.model';
import { AiService } from '../../services/ai.service';
import { ToastService } from '../../../../shared/services/toast.service';

type HistoryTab = 'history' | 'errors' | 'retry';

const PAGE_SIZE = 20;

@Component({
  selector: 'app-ai-history',
  templateUrl: './ai-history.component.html',
  styleUrls: ['./ai-history.component.scss'],
  standalone: false,
})
export class AiHistoryComponent implements OnInit {
  activeTab: HistoryTab = 'history';
  providerOptions: AiProvider[] = [];
  selectedRequest: AiGenerationRequest | null = null;

  historyFilter: AiHistoryFilter = { ...DEFAULT_AI_HISTORY_FILTER };
  historyRequests: AiGenerationRequest[] = [];
  historyLoading = true;
  historyPage = 0;
  historyTotalElements = 0;
  historyTotalPages = 0;

  errorsRequests: AiGenerationRequest[] = [];
  errorsLoading = true;
  errorsLoaded = false;
  errorsPage = 0;
  errorsTotalElements = 0;
  errorsTotalPages = 0;

  retryRequests: AiGenerationRequest[] = [];
  retryLoading = true;
  retryLoaded = false;
  retryPage = 0;
  retryTotalElements = 0;
  retryTotalPages = 0;
  retryingId: string | null = null;

  constructor(
    private readonly aiService: AiService,
    private readonly toast: ToastService,
  ) {}

  ngOnInit(): void {
    this.aiService.getProviders().subscribe({
      next: (providers) => (this.providerOptions = providers),
      error: () => undefined,
    });
    this.loadHistory();
  }

  onSelectTab(tab: HistoryTab): void {
    this.activeTab = tab;
    if (tab === 'errors' && !this.errorsLoaded) {
      this.loadErrors();
    }
    if (tab === 'retry' && !this.retryLoaded) {
      this.loadRetryQueue();
    }
  }

  onHistoryFilterChange(filter: AiHistoryFilter): void {
    this.historyFilter = filter;
    this.historyPage = 0;
    this.loadHistory();
  }

  onHistoryPageChange(page: number): void {
    if (page >= 0 && page < this.historyTotalPages) {
      this.historyPage = page;
      this.loadHistory();
    }
  }

  onErrorsPageChange(page: number): void {
    if (page >= 0 && page < this.errorsTotalPages) {
      this.errorsPage = page;
      this.loadErrors();
    }
  }

  onRetryPageChange(page: number): void {
    if (page >= 0 && page < this.retryTotalPages) {
      this.retryPage = page;
      this.loadRetryQueue();
    }
  }

  onRowSelected(request: AiGenerationRequest): void {
    this.selectedRequest = request;
  }

  onCloseDetail(): void {
    this.selectedRequest = null;
  }

  onRetryRequested(request: AiGenerationRequest): void {
    this.retryingId = request.id;
    this.aiService.retry(request.id).subscribe({
      next: (updated) => {
        this.retryingId = null;
        this.toast.success(updated.status === 'FAILED' ? 'Retry attempted, but it failed again.' : 'Retry succeeded.');
        this.loadRetryQueue();
      },
      error: (error) => {
        this.retryingId = null;
        this.toast.error(error?.error?.message ?? 'Unable to retry this request.');
      },
    });
  }

  private loadHistory(): void {
    this.historyLoading = true;
    this.aiService.getHistory(this.historyFilter, this.historyPage, PAGE_SIZE).subscribe({
      next: (result) => {
        this.historyRequests = result.content;
        this.historyTotalElements = result.totalElements;
        this.historyTotalPages = result.totalPages;
        this.historyLoading = false;
      },
      error: () => (this.historyLoading = false),
    });
  }

  private loadErrors(): void {
    this.errorsLoading = true;
    this.aiService.getErrorLogs(this.errorsPage, PAGE_SIZE).subscribe({
      next: (result) => {
        this.errorsRequests = result.content;
        this.errorsTotalElements = result.totalElements;
        this.errorsTotalPages = result.totalPages;
        this.errorsLoading = false;
        this.errorsLoaded = true;
      },
      error: () => (this.errorsLoading = false),
    });
  }

  private loadRetryQueue(): void {
    this.retryLoading = true;
    this.aiService.getRetryQueue(this.retryPage, PAGE_SIZE).subscribe({
      next: (result) => {
        this.retryRequests = result.content;
        this.retryTotalElements = result.totalElements;
        this.retryTotalPages = result.totalPages;
        this.retryLoading = false;
        this.retryLoaded = true;
      },
      error: () => (this.retryLoading = false),
    });
  }
}

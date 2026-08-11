import { Component, EventEmitter, Input, Output } from '@angular/core';
import { AI_CONTENT_TYPE_LABELS, AiGenerationRequest } from '../../models/ai-generation-request.model';

/** Reusable list table shared by the History, Error Logs and Retry Queue views. */
@Component({
  selector: 'app-ai-history-table',
  templateUrl: './ai-history-table.component.html',
  styleUrls: ['./ai-history-table.component.scss'],
  standalone: false,
})
export class AiHistoryTableComponent {
  @Input() requests: AiGenerationRequest[] = [];
  @Input() loading = false;
  @Input() showRetryAction = false;
  @Input() retryingId: string | null = null;

  @Output() readonly rowSelected = new EventEmitter<AiGenerationRequest>();
  @Output() readonly retryRequested = new EventEmitter<AiGenerationRequest>();

  readonly skeletonRows = Array.from({ length: 6 });
  readonly contentTypeLabels = AI_CONTENT_TYPE_LABELS;
}

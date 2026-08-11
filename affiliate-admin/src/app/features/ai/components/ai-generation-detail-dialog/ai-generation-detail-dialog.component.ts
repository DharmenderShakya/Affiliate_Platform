import { Component, EventEmitter, Input, Output } from '@angular/core';
import { AI_CONTENT_TYPE_LABELS, AiGenerationRequest } from '../../models/ai-generation-request.model';

@Component({
  selector: 'app-ai-generation-detail-dialog',
  templateUrl: './ai-generation-detail-dialog.component.html',
  styleUrls: ['./ai-generation-detail-dialog.component.scss'],
  standalone: false,
})
export class AiGenerationDetailDialogComponent {
  @Input() visible = false;
  @Input() request: AiGenerationRequest | null = null;
  @Output() readonly closed = new EventEmitter<void>();

  readonly contentTypeLabels = AI_CONTENT_TYPE_LABELS;

  onClose(): void {
    this.closed.emit();
  }
}

import { Component, EventEmitter, Input, Output } from '@angular/core';
import { AI_CONTENT_TYPE_LABELS, PromptTemplate } from '../../models/prompt-template.model';

@Component({
  selector: 'app-prompt-template-table',
  templateUrl: './prompt-template-table.component.html',
  styleUrls: ['./prompt-template-table.component.scss'],
  standalone: false,
})
export class PromptTemplateTableComponent {
  @Input() templates: PromptTemplate[] = [];
  @Input() loading = false;
  @Input() togglingId: string | null = null;

  @Output() readonly view = new EventEmitter<PromptTemplate>();
  @Output() readonly edit = new EventEmitter<PromptTemplate>();
  @Output() readonly activeToggled = new EventEmitter<PromptTemplate>();
  @Output() readonly deleteRequested = new EventEmitter<PromptTemplate>();

  readonly skeletonRows = Array.from({ length: 6 });
  readonly contentTypeLabels = AI_CONTENT_TYPE_LABELS;
}

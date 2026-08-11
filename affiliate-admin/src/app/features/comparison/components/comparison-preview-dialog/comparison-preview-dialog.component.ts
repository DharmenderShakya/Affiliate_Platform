import { Component, EventEmitter, Input, Output } from '@angular/core';
import { Comparison } from '../../models/comparison.model';

/** Read-only "what will this look like" preview of a comparison, rendered in a modal. */
@Component({
  selector: 'app-comparison-preview-dialog',
  templateUrl: './comparison-preview-dialog.component.html',
  styleUrls: ['./comparison-preview-dialog.component.scss'],
  standalone: false,
})
export class ComparisonPreviewDialogComponent {
  @Input() visible = false;
  @Input() comparison: Comparison | null = null;
  @Output() readonly closed = new EventEmitter<void>();

  get sortedProducts() {
    return [...(this.comparison?.products ?? [])].sort((a, b) => a.displayOrder - b.displayOrder);
  }

  get sortedAttributes() {
    return [...(this.comparison?.attributes ?? [])].sort((a, b) => a.displayOrder - b.displayOrder);
  }

  valueFor(attributeId: string, comparisonProductId: string): string {
    const attribute = this.sortedAttributes.find((a) => a.id === attributeId);
    return attribute?.values.find((v) => v.comparisonProductId === comparisonProductId)?.value ?? '—';
  }

  onClose(): void {
    this.closed.emit();
  }
}

import { Component, EventEmitter, Input, Output } from '@angular/core';
import { BuyingGuide } from '../../models/buying-guide.model';

/** Read-only "what will this look like" preview of a guide, rendered in a modal. */
@Component({
  selector: 'app-buying-guide-preview-dialog',
  templateUrl: './buying-guide-preview-dialog.component.html',
  styleUrls: ['./buying-guide-preview-dialog.component.scss'],
  standalone: false,
})
export class BuyingGuidePreviewDialogComponent {
  @Input() visible = false;
  @Input() guide: BuyingGuide | null = null;
  @Output() readonly closed = new EventEmitter<void>();

  get sortedSections() {
    return [...(this.guide?.sections ?? [])].sort((a, b) => a.displayOrder - b.displayOrder);
  }

  get sortedProducts() {
    return [...(this.guide?.products ?? [])].sort((a, b) => a.displayOrder - b.displayOrder);
  }

  onClose(): void {
    this.closed.emit();
  }
}

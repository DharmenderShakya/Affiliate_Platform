import { Component, Input } from '@angular/core';
import { AiGenerationStatus } from '../../models/ai-generation-request.model';

const STATUS_BADGE_CLASS: Record<AiGenerationStatus, string> = {
  PENDING: 'text-bg-secondary',
  PROCESSING: 'text-bg-info',
  COMPLETED: 'text-bg-success',
  FAILED: 'text-bg-danger',
};

const STATUS_ICON: Record<AiGenerationStatus, string> = {
  PENDING: 'bi-hourglass',
  PROCESSING: 'bi-arrow-repeat',
  COMPLETED: 'bi-check-circle',
  FAILED: 'bi-x-circle',
};

@Component({
  selector: 'app-ai-status-badge',
  templateUrl: './ai-status-badge.component.html',
  styleUrls: ['./ai-status-badge.component.scss'],
  standalone: false,
})
export class AiStatusBadgeComponent {
  @Input({ required: true }) status!: AiGenerationStatus;

  get badgeClass(): string {
    return STATUS_BADGE_CLASS[this.status];
  }

  get icon(): string {
    return STATUS_ICON[this.status];
  }
}

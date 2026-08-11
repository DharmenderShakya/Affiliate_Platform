import { Component, Input } from '@angular/core';
import { ComparisonStatus } from '../../models/comparison.model';

const STATUS_BADGE_CLASS: Record<ComparisonStatus, string> = {
  DRAFT: 'text-bg-secondary',
  IN_REVIEW: 'text-bg-warning',
  SCHEDULED: 'text-bg-info',
  PUBLISHED: 'text-bg-success',
};

const STATUS_LABEL: Record<ComparisonStatus, string> = {
  DRAFT: 'Draft',
  IN_REVIEW: 'In Review',
  SCHEDULED: 'Scheduled',
  PUBLISHED: 'Published',
};

const STATUS_ICON: Record<ComparisonStatus, string> = {
  DRAFT: 'bi-pencil',
  IN_REVIEW: 'bi-hourglass-split',
  SCHEDULED: 'bi-calendar-event',
  PUBLISHED: 'bi-check-circle',
};

/** Reusable workflow-status pill, shared by the table, view page and publishing tab. */
@Component({
  selector: 'app-comparison-status-badge',
  templateUrl: './comparison-status-badge.component.html',
  styleUrls: ['./comparison-status-badge.component.scss'],
  standalone: false,
})
export class ComparisonStatusBadgeComponent {
  @Input({ required: true }) status!: ComparisonStatus;

  get badgeClass(): string {
    return STATUS_BADGE_CLASS[this.status];
  }

  get label(): string {
    return STATUS_LABEL[this.status];
  }

  get icon(): string {
    return STATUS_ICON[this.status];
  }
}

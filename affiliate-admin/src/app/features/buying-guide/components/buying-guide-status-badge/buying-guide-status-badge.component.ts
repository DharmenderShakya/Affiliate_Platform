import { Component, Input } from '@angular/core';
import { BuyingGuideStatus } from '../../models/buying-guide.model';

const STATUS_BADGE_CLASS: Record<BuyingGuideStatus, string> = {
  DRAFT: 'text-bg-secondary',
  IN_REVIEW: 'text-bg-warning',
  SCHEDULED: 'text-bg-info',
  PUBLISHED: 'text-bg-success',
};

const STATUS_LABEL: Record<BuyingGuideStatus, string> = {
  DRAFT: 'Draft',
  IN_REVIEW: 'In Review',
  SCHEDULED: 'Scheduled',
  PUBLISHED: 'Published',
};

const STATUS_ICON: Record<BuyingGuideStatus, string> = {
  DRAFT: 'bi-pencil',
  IN_REVIEW: 'bi-hourglass-split',
  SCHEDULED: 'bi-calendar-event',
  PUBLISHED: 'bi-check-circle',
};

/** Reusable workflow-status pill, shared by the table, view page and publishing tab. */
@Component({
  selector: 'app-buying-guide-status-badge',
  templateUrl: './buying-guide-status-badge.component.html',
  styleUrls: ['./buying-guide-status-badge.component.scss'],
  standalone: false,
})
export class BuyingGuideStatusBadgeComponent {
  @Input({ required: true }) status!: BuyingGuideStatus;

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

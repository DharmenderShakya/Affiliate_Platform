import { Component, EventEmitter, Input, Output } from '@angular/core';
import { Comparison } from '../../models/comparison.model';
import { ComparisonRequest } from '../../models/comparison-request.model';
import { ComparisonService } from '../../services/comparison.service';
import { ToastService } from '../../../../shared/services/toast.service';

/**
 * Publishing tab: workflow status transitions and the featured flag.
 *
 * The backend models DRAFT -> IN_REVIEW -> SCHEDULED/PUBLISHED with no
 * separate approve/reject/unpublish/feature endpoints. So here:
 *  - "Approve" (from IN_REVIEW) and "Reject" (from IN_REVIEW) are the same
 *    publish/saveDraft transitions used elsewhere, just labeled for the
 *    review context.
 *  - "Unpublish" and "Feature/Unfeature" are done via saveDraft/update
 *    with the comparison's own current content, since those are the only
 *    endpoints that can change status back to DRAFT or flip `featured`.
 *  - There is no ARCHIVED status on the backend, so it is not offered here.
 */
@Component({
  selector: 'app-comparison-publishing-tab',
  templateUrl: './comparison-publishing-tab.component.html',
  styleUrls: ['./comparison-publishing-tab.component.scss'],
  standalone: false,
})
export class ComparisonPublishingTabComponent {
  @Input({ required: true }) comparison!: Comparison;
  @Output() readonly updated = new EventEmitter<Comparison>();

  busy = false;
  showScheduleForm = false;
  scheduleDate: string | null = null;

  constructor(
    private readonly comparisonService: ComparisonService,
    private readonly toast: ToastService,
  ) {}

  get isInReview(): boolean {
    return this.comparison.status === 'IN_REVIEW';
  }

  get canSubmitForReview(): boolean {
    return this.comparison.status === 'DRAFT';
  }

  get canPublish(): boolean {
    return this.comparison.status !== 'PUBLISHED' && !this.isInReview;
  }

  get canSchedule(): boolean {
    return this.comparison.status !== 'PUBLISHED';
  }

  get canRevertToDraft(): boolean {
    return this.comparison.status !== 'DRAFT' && !this.isInReview;
  }

  onSubmitForReview(): void {
    this.busy = true;
    this.comparisonService.submitForReview(this.comparison.id).subscribe({
      next: (updated) => {
        this.busy = false;
        this.updated.emit(updated);
        this.toast.success(`"${updated.title}" submitted for review.`);
      },
      error: (error) => {
        this.busy = false;
        this.toast.error(error?.error?.message ?? 'Unable to submit comparison for review.');
      },
    });
  }

  onPublish(): void {
    this.busy = true;
    this.comparisonService.publish(this.comparison.id).subscribe({
      next: (updated) => {
        this.busy = false;
        this.updated.emit(updated);
        this.toast.success(`"${updated.title}" published.`);
      },
      error: (error) => {
        this.busy = false;
        this.toast.error(error?.error?.message ?? 'Unable to publish comparison.');
      },
    });
  }

  onApprove(): void {
    this.busy = true;
    this.comparisonService.publish(this.comparison.id).subscribe({
      next: (updated) => {
        this.busy = false;
        this.updated.emit(updated);
        this.toast.success(`"${updated.title}" approved and published.`);
      },
      error: (error) => {
        this.busy = false;
        this.toast.error(error?.error?.message ?? 'Unable to approve comparison.');
      },
    });
  }

  onReject(): void {
    this.busy = true;
    this.comparisonService.saveDraft(this.comparison.id, this.toRequest(this.comparison.featured)).subscribe({
      next: (updated) => {
        this.busy = false;
        this.updated.emit(updated);
        this.toast.success(`"${updated.title}" rejected and sent back to draft.`);
      },
      error: (error) => {
        this.busy = false;
        this.toast.error(error?.error?.message ?? 'Unable to reject comparison.');
      },
    });
  }

  onToggleScheduleForm(): void {
    this.showScheduleForm = !this.showScheduleForm;
  }

  onConfirmSchedule(): void {
    if (!this.scheduleDate) {
      return;
    }

    const scheduledPublishAt = new Date(this.scheduleDate).toISOString();
    this.busy = true;

    this.comparisonService.schedulePublication(this.comparison.id, { scheduledPublishAt }).subscribe({
      next: (updated) => {
        this.busy = false;
        this.showScheduleForm = false;
        this.scheduleDate = null;
        this.updated.emit(updated);
        this.toast.success(`"${updated.title}" scheduled for publication.`);
      },
      error: (error) => {
        this.busy = false;
        this.toast.error(error?.error?.message ?? 'Unable to schedule comparison.');
      },
    });
  }

  /** Unpublish: saveDraft forces status back to DRAFT regardless of the current status - the only way to "unpublish". */
  onRevertToDraft(): void {
    this.busy = true;
    this.comparisonService.saveDraft(this.comparison.id, this.toRequest(this.comparison.featured)).subscribe({
      next: (updated) => {
        this.busy = false;
        this.updated.emit(updated);
        this.toast.success(`"${updated.title}" reverted to draft.`);
      },
      error: (error) => {
        this.busy = false;
        this.toast.error(error?.error?.message ?? 'Unable to revert comparison to draft.');
      },
    });
  }

  onToggleFeatured(): void {
    const nextFeatured = !this.comparison.featured;
    this.busy = true;
    this.comparisonService.update(this.comparison.id, this.toRequest(nextFeatured)).subscribe({
      next: (updated) => {
        this.busy = false;
        this.updated.emit(updated);
        this.toast.success(nextFeatured ? `"${updated.title}" marked as featured.` : `"${updated.title}" removed from featured.`);
      },
      error: (error) => {
        this.busy = false;
        this.toast.error(error?.error?.message ?? 'Unable to update featured status.');
      },
    });
  }

  private toRequest(featured: boolean): ComparisonRequest {
    return {
      title: this.comparison.title,
      slug: this.comparison.slug,
      excerpt: this.comparison.excerpt ?? undefined,
      content: this.comparison.content,
      featuredImageUrl: this.comparison.featuredImageUrl ?? undefined,
      categoryId: this.comparison.categoryId,
      tagIds: this.comparison.tags.map((tag) => tag.id),
      featured,
    };
  }
}

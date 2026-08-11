import { Component, EventEmitter, Input, Output } from '@angular/core';
import { BuyingGuide } from '../../models/buying-guide.model';
import { BuyingGuideRequest } from '../../models/buying-guide-request.model';
import { BuyingGuideService } from '../../services/buying-guide.service';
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
 *    with the guide's own current content, since those are the only
 *    endpoints that can change status back to DRAFT or flip `featured`.
 *  - There is no ARCHIVED status on the backend, so it is not offered here.
 */
@Component({
  selector: 'app-buying-guide-publishing-tab',
  templateUrl: './buying-guide-publishing-tab.component.html',
  styleUrls: ['./buying-guide-publishing-tab.component.scss'],
  standalone: false,
})
export class BuyingGuidePublishingTabComponent {
  @Input({ required: true }) guide!: BuyingGuide;
  @Output() readonly updated = new EventEmitter<BuyingGuide>();

  busy = false;
  showScheduleForm = false;
  scheduleDate: string | null = null;

  constructor(
    private readonly buyingGuideService: BuyingGuideService,
    private readonly toast: ToastService,
  ) {}

  get isInReview(): boolean {
    return this.guide.status === 'IN_REVIEW';
  }

  get canSubmitForReview(): boolean {
    return this.guide.status === 'DRAFT';
  }

  get canPublish(): boolean {
    return this.guide.status !== 'PUBLISHED' && !this.isInReview;
  }

  get canSchedule(): boolean {
    return this.guide.status !== 'PUBLISHED';
  }

  get canRevertToDraft(): boolean {
    return this.guide.status !== 'DRAFT' && !this.isInReview;
  }

  onSubmitForReview(): void {
    this.busy = true;
    this.buyingGuideService.submitForReview(this.guide.id).subscribe({
      next: (updated) => {
        this.busy = false;
        this.updated.emit(updated);
        this.toast.success(`"${updated.title}" submitted for review.`);
      },
      error: (error) => {
        this.busy = false;
        this.toast.error(error?.error?.message ?? 'Unable to submit guide for review.');
      },
    });
  }

  onPublish(): void {
    this.busy = true;
    this.buyingGuideService.publish(this.guide.id).subscribe({
      next: (updated) => {
        this.busy = false;
        this.updated.emit(updated);
        this.toast.success(`"${updated.title}" published.`);
      },
      error: (error) => {
        this.busy = false;
        this.toast.error(error?.error?.message ?? 'Unable to publish guide.');
      },
    });
  }

  onApprove(): void {
    this.busy = true;
    this.buyingGuideService.publish(this.guide.id).subscribe({
      next: (updated) => {
        this.busy = false;
        this.updated.emit(updated);
        this.toast.success(`"${updated.title}" approved and published.`);
      },
      error: (error) => {
        this.busy = false;
        this.toast.error(error?.error?.message ?? 'Unable to approve guide.');
      },
    });
  }

  onReject(): void {
    this.busy = true;
    this.buyingGuideService.saveDraft(this.guide.id, this.toRequest(this.guide.featured)).subscribe({
      next: (updated) => {
        this.busy = false;
        this.updated.emit(updated);
        this.toast.success(`"${updated.title}" rejected and sent back to draft.`);
      },
      error: (error) => {
        this.busy = false;
        this.toast.error(error?.error?.message ?? 'Unable to reject guide.');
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

    this.buyingGuideService.schedulePublication(this.guide.id, { scheduledPublishAt }).subscribe({
      next: (updated) => {
        this.busy = false;
        this.showScheduleForm = false;
        this.scheduleDate = null;
        this.updated.emit(updated);
        this.toast.success(`"${updated.title}" scheduled for publication.`);
      },
      error: (error) => {
        this.busy = false;
        this.toast.error(error?.error?.message ?? 'Unable to schedule guide.');
      },
    });
  }

  /** Unpublish: saveDraft forces status back to DRAFT regardless of the current status - the only way to "unpublish". */
  onRevertToDraft(): void {
    this.busy = true;
    this.buyingGuideService.saveDraft(this.guide.id, this.toRequest(this.guide.featured)).subscribe({
      next: (updated) => {
        this.busy = false;
        this.updated.emit(updated);
        this.toast.success(`"${updated.title}" reverted to draft.`);
      },
      error: (error) => {
        this.busy = false;
        this.toast.error(error?.error?.message ?? 'Unable to revert guide to draft.');
      },
    });
  }

  onToggleFeatured(): void {
    const nextFeatured = !this.guide.featured;
    this.busy = true;
    this.buyingGuideService.update(this.guide.id, this.toRequest(nextFeatured)).subscribe({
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

  private toRequest(featured: boolean): BuyingGuideRequest {
    return {
      title: this.guide.title,
      slug: this.guide.slug,
      excerpt: this.guide.excerpt ?? undefined,
      content: this.guide.content,
      featuredImageUrl: this.guide.featuredImageUrl ?? undefined,
      categoryId: this.guide.categoryId,
      tagIds: this.guide.tags.map((tag) => tag.id),
      featured,
    };
  }
}

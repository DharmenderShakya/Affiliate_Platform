import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { BuyingGuide } from '../../models/buying-guide.model';
import { BuyingGuideRequest } from '../../models/buying-guide-request.model';
import { BuyingGuideService } from '../../services/buying-guide.service';
import { ToastService } from '../../../../shared/services/toast.service';

@Component({
  selector: 'app-buying-guide-edit',
  templateUrl: './buying-guide-edit.component.html',
  styleUrls: ['./buying-guide-edit.component.scss'],
  standalone: false,
})
export class BuyingGuideEditComponent implements OnInit {
  guide: BuyingGuide | null = null;
  loading = true;
  submitting = false;
  savingDraft = false;
  errorMessage: string | null = null;

  private id!: string;

  constructor(
    private readonly route: ActivatedRoute,
    private readonly router: Router,
    private readonly buyingGuideService: BuyingGuideService,
    private readonly toast: ToastService,
  ) {}

  ngOnInit(): void {
    this.id = this.route.snapshot.paramMap.get('id')!;

    this.buyingGuideService.getById(this.id).subscribe({
      next: (guide) => {
        this.guide = guide;
        this.loading = false;
      },
      error: (error) => {
        this.loading = false;
        this.errorMessage = error?.error?.message ?? 'Unable to load buying guide.';
      },
    });
  }

  onSubmit(request: BuyingGuideRequest): void {
    this.submitting = true;
    this.errorMessage = null;

    this.buyingGuideService.update(this.id, request).subscribe({
      next: (guide) => {
        this.submitting = false;
        this.toast.success(`Buying guide "${guide.title}" updated successfully.`);
        this.router.navigate(['/buying-guides', guide.id]);
      },
      error: (error) => {
        this.submitting = false;
        this.errorMessage = error?.error?.message ?? 'Unable to update buying guide. Please try again.';
      },
    });
  }

  onSaveAsDraft(request: BuyingGuideRequest): void {
    this.savingDraft = true;
    this.errorMessage = null;

    this.buyingGuideService.saveDraft(this.id, request).subscribe({
      next: (guide) => {
        this.savingDraft = false;
        this.toast.success(`Buying guide "${guide.title}" saved as a draft.`);
        this.router.navigate(['/buying-guides', guide.id]);
      },
      error: (error) => {
        this.savingDraft = false;
        this.errorMessage = error?.error?.message ?? 'Unable to save draft. Please try again.';
      },
    });
  }

  onCancel(): void {
    this.router.navigate(['/buying-guides']);
  }
}

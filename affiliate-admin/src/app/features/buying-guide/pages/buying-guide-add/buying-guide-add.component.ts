import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { BuyingGuideRequest } from '../../models/buying-guide-request.model';
import { BuyingGuideService } from '../../services/buying-guide.service';
import { ToastService } from '../../../../shared/services/toast.service';

@Component({
  selector: 'app-buying-guide-add',
  templateUrl: './buying-guide-add.component.html',
  styleUrls: ['./buying-guide-add.component.scss'],
  standalone: false,
})
export class BuyingGuideAddComponent {
  submitting = false;
  errorMessage: string | null = null;

  constructor(
    private readonly buyingGuideService: BuyingGuideService,
    private readonly router: Router,
    private readonly toast: ToastService,
  ) {}

  onSubmit(request: BuyingGuideRequest): void {
    this.submitting = true;
    this.errorMessage = null;

    this.buyingGuideService.create(request).subscribe({
      next: (guide) => {
        this.submitting = false;
        this.toast.success(`Buying guide "${guide.title}" created as a draft.`);
        this.router.navigate(['/buying-guides', guide.id]);
      },
      error: (error) => {
        this.submitting = false;
        this.errorMessage = error?.error?.message ?? 'Unable to create buying guide. Please try again.';
      },
    });
  }

  onCancel(): void {
    this.router.navigate(['/buying-guides']);
  }
}

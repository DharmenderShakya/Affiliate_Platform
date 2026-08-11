import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { ComparisonRequest } from '../../models/comparison-request.model';
import { ComparisonService } from '../../services/comparison.service';
import { ToastService } from '../../../../shared/services/toast.service';

@Component({
  selector: 'app-comparison-add',
  templateUrl: './comparison-add.component.html',
  styleUrls: ['./comparison-add.component.scss'],
  standalone: false,
})
export class ComparisonAddComponent {
  submitting = false;
  errorMessage: string | null = null;

  constructor(
    private readonly comparisonService: ComparisonService,
    private readonly router: Router,
    private readonly toast: ToastService,
  ) {}

  onSubmit(request: ComparisonRequest): void {
    this.submitting = true;
    this.errorMessage = null;

    this.comparisonService.create(request).subscribe({
      next: (comparison) => {
        this.submitting = false;
        this.toast.success(`Comparison "${comparison.title}" created as a draft.`);
        this.router.navigate(['/comparisons', comparison.id]);
      },
      error: (error) => {
        this.submitting = false;
        this.errorMessage = error?.error?.message ?? 'Unable to create comparison. Please try again.';
      },
    });
  }

  onCancel(): void {
    this.router.navigate(['/comparisons']);
  }
}

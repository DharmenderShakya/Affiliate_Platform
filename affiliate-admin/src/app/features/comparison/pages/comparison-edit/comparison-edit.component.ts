import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { Comparison } from '../../models/comparison.model';
import { ComparisonRequest } from '../../models/comparison-request.model';
import { ComparisonService } from '../../services/comparison.service';
import { ToastService } from '../../../../shared/services/toast.service';

@Component({
  selector: 'app-comparison-edit',
  templateUrl: './comparison-edit.component.html',
  styleUrls: ['./comparison-edit.component.scss'],
  standalone: false,
})
export class ComparisonEditComponent implements OnInit {
  comparison: Comparison | null = null;
  loading = true;
  submitting = false;
  savingDraft = false;
  errorMessage: string | null = null;

  private id!: string;

  constructor(
    private readonly route: ActivatedRoute,
    private readonly router: Router,
    private readonly comparisonService: ComparisonService,
    private readonly toast: ToastService,
  ) {}

  ngOnInit(): void {
    this.id = this.route.snapshot.paramMap.get('id')!;

    this.comparisonService.getById(this.id).subscribe({
      next: (comparison) => {
        this.comparison = comparison;
        this.loading = false;
      },
      error: (error) => {
        this.loading = false;
        this.errorMessage = error?.error?.message ?? 'Unable to load comparison.';
      },
    });
  }

  onSubmit(request: ComparisonRequest): void {
    this.submitting = true;
    this.errorMessage = null;

    this.comparisonService.update(this.id, request).subscribe({
      next: (comparison) => {
        this.submitting = false;
        this.toast.success(`Comparison "${comparison.title}" updated successfully.`);
        this.router.navigate(['/comparisons', comparison.id]);
      },
      error: (error) => {
        this.submitting = false;
        this.errorMessage = error?.error?.message ?? 'Unable to update comparison. Please try again.';
      },
    });
  }

  onSaveAsDraft(request: ComparisonRequest): void {
    this.savingDraft = true;
    this.errorMessage = null;

    this.comparisonService.saveDraft(this.id, request).subscribe({
      next: (comparison) => {
        this.savingDraft = false;
        this.toast.success(`Comparison "${comparison.title}" saved as a draft.`);
        this.router.navigate(['/comparisons', comparison.id]);
      },
      error: (error) => {
        this.savingDraft = false;
        this.errorMessage = error?.error?.message ?? 'Unable to save draft. Please try again.';
      },
    });
  }

  onCancel(): void {
    this.router.navigate(['/comparisons']);
  }
}

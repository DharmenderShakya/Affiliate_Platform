import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { BrandRequest } from '../../models/brand-request.model';
import { BrandService } from '../../services/brand.service';
import { ToastService } from '../../../../shared/services/toast.service';

@Component({
  selector: 'app-brand-add',
  templateUrl: './brand-add.component.html',
  styleUrls: ['./brand-add.component.scss'],
  standalone: false,
})
export class BrandAddComponent {
  submitting = false;
  errorMessage: string | null = null;

  constructor(
    private readonly brandService: BrandService,
    private readonly router: Router,
    private readonly toast: ToastService,
  ) {}

  onSubmit(request: BrandRequest): void {
    this.submitting = true;
    this.errorMessage = null;

    this.brandService.create(request).subscribe({
      next: (brand) => {
        this.submitting = false;
        this.toast.success(`Brand "${brand.name}" created successfully.`);
        this.router.navigate(['/brands']);
      },
      error: (error) => {
        this.submitting = false;
        this.errorMessage = error?.error?.message ?? 'Unable to create brand. Please try again.';
      },
    });
  }

  onCancel(): void {
    this.router.navigate(['/brands']);
  }
}

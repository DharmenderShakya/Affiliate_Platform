import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { Brand } from '../../models/brand.model';
import { BrandRequest } from '../../models/brand-request.model';
import { BrandService } from '../../services/brand.service';
import { ToastService } from '../../../../shared/services/toast.service';

@Component({
  selector: 'app-brand-edit',
  templateUrl: './brand-edit.component.html',
  styleUrls: ['./brand-edit.component.scss'],
  standalone: false,
})
export class BrandEditComponent implements OnInit {
  brand: Brand | null = null;
  loading = true;
  submitting = false;
  errorMessage: string | null = null;

  private id!: string;

  constructor(
    private readonly route: ActivatedRoute,
    private readonly router: Router,
    private readonly brandService: BrandService,
    private readonly toast: ToastService,
  ) {}

  ngOnInit(): void {
    this.id = this.route.snapshot.paramMap.get('id')!;

    this.brandService.getById(this.id).subscribe({
      next: (brand) => {
        this.brand = brand;
        this.loading = false;
      },
      error: (error) => {
        this.loading = false;
        this.errorMessage = error?.error?.message ?? 'Unable to load brand.';
      },
    });
  }

  onSubmit(request: BrandRequest): void {
    this.submitting = true;
    this.errorMessage = null;

    this.brandService.update(this.id, request).subscribe({
      next: (brand) => {
        this.submitting = false;
        this.toast.success(`Brand "${brand.name}" updated successfully.`);
        this.router.navigate(['/brands']);
      },
      error: (error) => {
        this.submitting = false;
        this.errorMessage = error?.error?.message ?? 'Unable to update brand. Please try again.';
      },
    });
  }

  onCancel(): void {
    this.router.navigate(['/brands']);
  }
}

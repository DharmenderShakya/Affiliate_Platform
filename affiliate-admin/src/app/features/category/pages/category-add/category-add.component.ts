import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { CategoryRequest } from '../../models/category-request.model';
import { CategoryService } from '../../services/category.service';
import { ToastService } from '../../../../shared/services/toast.service';

@Component({
  selector: 'app-category-add',
  templateUrl: './category-add.component.html',
  styleUrls: ['./category-add.component.scss'],
  standalone: false,
})
export class CategoryAddComponent {
  submitting = false;
  errorMessage: string | null = null;

  constructor(
    private readonly categoryService: CategoryService,
    private readonly router: Router,
    private readonly toast: ToastService,
  ) {}

  onSubmit(request: CategoryRequest): void {
    this.submitting = true;
    this.errorMessage = null;

    this.categoryService.create(request).subscribe({
      next: (category) => {
        this.submitting = false;
        this.toast.success(`Category "${category.name}" created successfully.`);
        this.router.navigate(['/categories']);
      },
      error: (error) => {
        this.submitting = false;
        this.errorMessage = error?.error?.message ?? 'Unable to create category. Please try again.';
      },
    });
  }

  onCancel(): void {
    this.router.navigate(['/categories']);
  }
}

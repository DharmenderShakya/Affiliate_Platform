import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { Category } from '../../models/category.model';
import { CategoryRequest } from '../../models/category-request.model';
import { CategoryService } from '../../services/category.service';
import { ToastService } from '../../../../shared/services/toast.service';

@Component({
  selector: 'app-category-edit',
  templateUrl: './category-edit.component.html',
  styleUrls: ['./category-edit.component.scss'],
  standalone: false,
})
export class CategoryEditComponent implements OnInit {
  category: Category | null = null;
  loading = true;
  submitting = false;
  errorMessage: string | null = null;

  private id!: string;

  constructor(
    private readonly route: ActivatedRoute,
    private readonly router: Router,
    private readonly categoryService: CategoryService,
    private readonly toast: ToastService,
  ) {}

  ngOnInit(): void {
    this.id = this.route.snapshot.paramMap.get('id')!;

    this.categoryService.getById(this.id).subscribe({
      next: (category) => {
        this.category = category;
        this.loading = false;
      },
      error: (error) => {
        this.loading = false;
        this.errorMessage = error?.error?.message ?? 'Unable to load category.';
      },
    });
  }

  onSubmit(request: CategoryRequest): void {
    this.submitting = true;
    this.errorMessage = null;

    this.categoryService.update(this.id, request).subscribe({
      next: (category) => {
        this.submitting = false;
        this.toast.success(`Category "${category.name}" updated successfully.`);
        this.router.navigate(['/categories']);
      },
      error: (error) => {
        this.submitting = false;
        this.errorMessage = error?.error?.message ?? 'Unable to update category. Please try again.';
      },
    });
  }

  onCancel(): void {
    this.router.navigate(['/categories']);
  }
}

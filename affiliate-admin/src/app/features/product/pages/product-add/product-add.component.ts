import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { ProductRequest } from '../../models/product-request.model';
import { ProductService } from '../../services/product.service';
import { ToastService } from '../../../../shared/services/toast.service';

@Component({
  selector: 'app-product-add',
  templateUrl: './product-add.component.html',
  styleUrls: ['./product-add.component.scss'],
  standalone: false,
})
export class ProductAddComponent {
  submitting = false;
  errorMessage: string | null = null;

  constructor(
    private readonly productService: ProductService,
    private readonly router: Router,
    private readonly toast: ToastService,
  ) {}

  onSubmit(request: ProductRequest): void {
    this.submitting = true;
    this.errorMessage = null;

    this.productService.create(request).subscribe({
      next: (product) => {
        this.submitting = false;
        this.toast.success(`Product "${product.name}" created successfully.`);
        this.router.navigate(['/products']);
      },
      error: (error) => {
        this.submitting = false;
        this.errorMessage = error?.error?.message ?? 'Unable to create product. Please try again.';
      },
    });
  }

  onCancel(): void {
    this.router.navigate(['/products']);
  }
}

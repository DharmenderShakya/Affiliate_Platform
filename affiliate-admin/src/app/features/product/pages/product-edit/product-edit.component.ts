import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { Product } from '../../models/product.model';
import { ProductRequest } from '../../models/product-request.model';
import { ProductService } from '../../services/product.service';
import { ToastService } from '../../../../shared/services/toast.service';

@Component({
  selector: 'app-product-edit',
  templateUrl: './product-edit.component.html',
  styleUrls: ['./product-edit.component.scss'],
  standalone: false,
})
export class ProductEditComponent implements OnInit {
  product: Product | null = null;
  loading = true;
  submitting = false;
  errorMessage: string | null = null;

  private id!: string;

  constructor(
    private readonly route: ActivatedRoute,
    private readonly router: Router,
    private readonly productService: ProductService,
    private readonly toast: ToastService,
  ) {}

  ngOnInit(): void {
    this.id = this.route.snapshot.paramMap.get('id')!;

    this.productService.getById(this.id).subscribe({
      next: (product) => {
        this.product = product;
        this.loading = false;
      },
      error: (error) => {
        this.loading = false;
        this.errorMessage = error?.error?.message ?? 'Unable to load product.';
      },
    });
  }

  onSubmit(request: ProductRequest): void {
    this.submitting = true;
    this.errorMessage = null;

    this.productService.update(this.id, request).subscribe({
      next: (product) => {
        this.submitting = false;
        this.toast.success(`Product "${product.name}" updated successfully.`);
        this.router.navigate(['/products']);
      },
      error: (error) => {
        this.submitting = false;
        this.errorMessage = error?.error?.message ?? 'Unable to update product. Please try again.';
      },
    });
  }

  onCancel(): void {
    this.router.navigate(['/products']);
  }
}

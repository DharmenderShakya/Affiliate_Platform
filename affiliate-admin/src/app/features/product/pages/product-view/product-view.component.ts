import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { Product } from '../../models/product.model';
import { ProductService } from '../../services/product.service';
import { ToastService } from '../../../../shared/services/toast.service';

@Component({
  selector: 'app-product-view',
  templateUrl: './product-view.component.html',
  styleUrls: ['./product-view.component.scss'],
  standalone: false,
})
export class ProductViewComponent implements OnInit {
  product: Product | null = null;
  loading = true;
  errorMessage: string | null = null;
  activeBusy = false;
  publishBusy = false;

  constructor(
    private readonly route: ActivatedRoute,
    private readonly router: Router,
    private readonly productService: ProductService,
    private readonly toast: ToastService,
  ) {}

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id')!;

    this.productService.getById(id).subscribe({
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

  onEdit(): void {
    if (this.product) {
      this.router.navigate(['/products', this.product.id, 'edit']);
    }
  }

  onBack(): void {
    this.router.navigate(['/products']);
  }

  onToggleActive(): void {
    if (!this.product) {
      return;
    }

    this.activeBusy = true;
    const request$ = this.product.active
      ? this.productService.deactivate(this.product.id)
      : this.productService.activate(this.product.id);

    request$.subscribe({
      next: (updated) => {
        this.activeBusy = false;
        this.product = updated;
        this.toast.success(`Product "${updated.name}" is now ${updated.active ? 'active' : 'inactive'}.`);
      },
      error: (error) => {
        this.activeBusy = false;
        this.toast.error(error?.error?.message ?? 'Unable to update product status.');
      },
    });
  }

  onTogglePublished(): void {
    if (!this.product) {
      return;
    }

    this.publishBusy = true;
    const request$ = this.product.published
      ? this.productService.unpublish(this.product.id)
      : this.productService.publish(this.product.id);

    request$.subscribe({
      next: (updated) => {
        this.publishBusy = false;
        this.product = updated;
        this.toast.success(`Product "${updated.name}" is now ${updated.published ? 'published' : 'a draft'}.`);
      },
      error: (error) => {
        this.publishBusy = false;
        this.toast.error(error?.error?.message ?? 'Unable to update product publish state.');
      },
    });
  }
}

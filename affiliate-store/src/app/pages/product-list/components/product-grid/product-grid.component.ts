import { ChangeDetectionStrategy, Component, Input } from '@angular/core';
import { Product } from '../../../../shared/models/product.model';
import { StoreBrandSummary } from '../../../../shared/models/store-brand-summary.model';

@Component({
  selector: 'app-product-grid',
  templateUrl: './product-grid.component.html',
  styleUrl: './product-grid.component.scss',
  standalone: false,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ProductGridComponent {
  @Input() products: Product[] = [];
  @Input() brands: StoreBrandSummary[] = [];
  @Input() loading = false;

  readonly skeletonItems = Array.from({ length: 8 });

  trackByProductId(_index: number, product: Product): string {
    return product.id;
  }

  brandLogoUrl(product: Product): string | null {
    if (!product.brandId) {
      return null;
    }
    return this.brands.find((brand) => brand.id === product.brandId)?.logoUrl ?? null;
  }
}

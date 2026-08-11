import { ChangeDetectionStrategy, Component, Input } from '@angular/core';
import { Product } from '../../models/product.model';

/** Compact card for carousels/rails (Related Products, Recently Viewed, brand product rails) — lighter than the product-list grid card. */
@Component({
  selector: 'app-product-card-compact',
  templateUrl: './product-card-compact.component.html',
  styleUrl: './product-card-compact.component.scss',
  standalone: false,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ProductCardCompactComponent {
  @Input({ required: true }) product!: Product;

  get filledStars(): number {
    return Math.round(this.product.rating ?? 0);
  }

  get starIndexes(): number[] {
    return [0, 1, 2, 3, 4];
  }
}

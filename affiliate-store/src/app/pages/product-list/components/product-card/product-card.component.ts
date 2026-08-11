import { ChangeDetectionStrategy, Component, Input } from '@angular/core';
import { Product } from '../../../../shared/models/product.model';

@Component({
  selector: 'app-product-card',
  templateUrl: './product-card.component.html',
  styleUrl: './product-card.component.scss',
  standalone: false,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ProductCardComponent {
  @Input({ required: true }) product!: Product;
  /** Looked up by the container from the already-fetched brand filter list — Product itself has no logo field. */
  @Input() brandLogoUrl: string | null = null;

  get hasDiscount(): boolean {
    return this.product.discountPercent > 0;
  }

  get filledStars(): number {
    return Math.round(this.product.rating ?? 0);
  }

  get starIndexes(): number[] {
    return [0, 1, 2, 3, 4];
  }
}

import { Component, Input } from '@angular/core';
import { Product } from '../../../../shared/models/product.model';

@Component({
  selector: 'app-product-card',
  templateUrl: './product-card.component.html',
  styleUrl: './product-card.component.scss',
  standalone: false,
})
export class ProductCardComponent {
  @Input({ required: true }) product!: Product;

  get discountPercent(): number | null {
    const { price, discountPrice } = this.product;
    if (discountPrice == null || discountPrice >= price || price <= 0) {
      return null;
    }
    return Math.round(((price - discountPrice) / price) * 100);
  }

  get filledStars(): number {
    return Math.round(this.product.rating ?? 0);
  }

  get starIndexes(): number[] {
    return [0, 1, 2, 3, 4];
  }
}

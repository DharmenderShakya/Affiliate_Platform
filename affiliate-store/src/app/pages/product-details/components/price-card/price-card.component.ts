import { ChangeDetectionStrategy, Component, Input } from '@angular/core';
import { Product } from '../../../../shared/models/product.model';

@Component({
  selector: 'app-price-card',
  templateUrl: './price-card.component.html',
  styleUrl: './price-card.component.scss',
  standalone: false,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class PriceCardComponent {
  @Input({ required: true }) product!: Product;

  get hasDiscount(): boolean {
    return this.product.discountPercent > 0;
  }
}

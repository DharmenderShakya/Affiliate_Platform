import { ChangeDetectionStrategy, Component, Input } from '@angular/core';
import { Product } from '../../../../shared/models/product.model';

@Component({
  selector: 'app-affiliate-purchase-box',
  templateUrl: './affiliate-purchase-box.component.html',
  styleUrl: './affiliate-purchase-box.component.scss',
  standalone: false,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class AffiliatePurchaseBoxComponent {
  @Input({ required: true }) product!: Product;

  get hasDiscount(): boolean {
    return this.product.discountPercent > 0;
  }

  get buyButtonLabel(): string {
    return this.product.affiliateStoreName ? `Buy Now on ${this.product.affiliateStoreName}` : 'Buy Now';
  }
}

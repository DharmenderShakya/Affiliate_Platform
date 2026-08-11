import { ChangeDetectionStrategy, Component, Input } from '@angular/core';
import { ProsConsItem } from '../../../../shared/models/pros-cons-item.model';
import { BuyingGuideProductView } from '../../models/buying-guide-product-view.model';

@Component({
  selector: 'app-buying-guide-product',
  templateUrl: './buying-guide-product.component.html',
  styleUrl: './buying-guide-product.component.scss',
  standalone: false,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class BuyingGuideProductComponent {
  @Input({ required: true }) view!: BuyingGuideProductView;
  /** 1-based rank (#1-#5+), derived by the caller from displayOrder. */
  @Input({ required: true }) rank!: number;

  get pros(): ProsConsItem[] {
    return this.view.prosAndCons.filter((item) => item.type === 'PRO');
  }

  get cons(): ProsConsItem[] {
    return this.view.prosAndCons.filter((item) => item.type === 'CON');
  }

  get hasDiscount(): boolean {
    return this.view.product.discountPercent > 0;
  }

  get buyButtonLabel(): string {
    return this.view.product.affiliateStoreName ? `Buy Now on ${this.view.product.affiliateStoreName}` : 'Buy Now';
  }
}

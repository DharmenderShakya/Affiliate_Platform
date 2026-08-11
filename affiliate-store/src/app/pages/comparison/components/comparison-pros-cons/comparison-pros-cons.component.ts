import { ChangeDetectionStrategy, Component, Input } from '@angular/core';
import { ProsConsItem } from '../../../../shared/models/pros-cons-item.model';
import { ComparisonProductView } from '../../models/comparison-product-view.model';

@Component({
  selector: 'app-comparison-pros-cons',
  templateUrl: './comparison-pros-cons.component.html',
  styleUrl: './comparison-pros-cons.component.scss',
  standalone: false,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ComparisonProsConsComponent {
  @Input({ required: true }) view!: ComparisonProductView;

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

import { ChangeDetectionStrategy, Component, Input } from '@angular/core';
import { StoreComparisonSummary } from '../../models/store-comparison-summary.model';

@Component({
  selector: 'app-comparison-card',
  templateUrl: './comparison-card.component.html',
  styleUrl: './comparison-card.component.scss',
  standalone: false,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ComparisonCardComponent {
  @Input({ required: true }) comparison!: StoreComparisonSummary;

  get comparedProductNames(): string {
    const names = this.comparison.products.slice(0, 3).map((product) => product.name);
    const suffix = this.comparison.products.length > 3 ? '…' : '';
    return names.join(', ') + suffix;
  }

  trackByProductId(_index: number, product: { productId: string }): string {
    return product.productId;
  }
}

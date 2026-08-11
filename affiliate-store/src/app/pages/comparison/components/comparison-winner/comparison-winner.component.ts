import { ChangeDetectionStrategy, Component, Input } from '@angular/core';
import { COMPARISON_BADGE_LABELS, ComparisonProductBadge } from '../../models/comparison-product-badge.model';
import { ComparisonProductView } from '../../models/comparison-product-view.model';
import { ComparisonWinner } from '../../models/comparison-winner.model';

interface BadgedProduct {
  badge: ComparisonProductBadge;
  label: string;
  view: ComparisonProductView;
}

/**
 * Winner section. The headline winner + reason come straight from the
 * backend's algorithmic recommendation (ComparisonWinnerResponse) - never
 * fabricated client-side. Best Overall/Value/Performance/Budget badges are
 * likewise only shown for products an admin actually tagged with that badge.
 */
@Component({
  selector: 'app-comparison-winner',
  templateUrl: './comparison-winner.component.html',
  styleUrl: './comparison-winner.component.scss',
  standalone: false,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ComparisonWinnerComponent {
  @Input({ required: true }) winner!: ComparisonWinner;
  @Input() products: ComparisonProductView[] = [];

  get winnerProductSlug(): string | null {
    const match = this.products.find((view) => view.product.id === this.winner.productId);
    return match ? match.product.slug : null;
  }

  get badgedProducts(): BadgedProduct[] {
    return this.products
        .filter((view) => view.badge != null)
        .map((view) => ({ badge: view.badge as ComparisonProductBadge, label: COMPARISON_BADGE_LABELS[view.badge as ComparisonProductBadge], view }));
  }

  trackByBadge(_index: number, item: BadgedProduct): string {
    return item.badge;
  }
}

import { ChangeDetectionStrategy, Component, Input } from '@angular/core';
import { BUYING_GUIDE_BADGE_LABELS, BuyingGuideProductBadge } from '../../models/buying-guide-product-badge.model';

@Component({
  selector: 'app-buying-guide-ranking',
  templateUrl: './buying-guide-ranking.component.html',
  styleUrl: './buying-guide-ranking.component.scss',
  standalone: false,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class BuyingGuideRankingComponent {
  /** 1-based rank (#1-#5+), derived by the caller from displayOrder. */
  @Input({ required: true }) rank!: number;
  @Input() badge: BuyingGuideProductBadge | null = null;

  get badgeLabel(): string | null {
    return this.badge ? BUYING_GUIDE_BADGE_LABELS[this.badge] : null;
  }
}

import { ChangeDetectionStrategy, Component, Input } from '@angular/core';
import { ProductRatingBreakdown } from '../../models/product-rating-breakdown.model';

@Component({
  selector: 'app-rating-breakdown',
  templateUrl: './rating-breakdown.component.html',
  styleUrl: './rating-breakdown.component.scss',
  standalone: false,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class RatingBreakdownComponent {
  @Input() breakdown: ProductRatingBreakdown[] = [];

  percent(score: number): number {
    return (score / 5) * 100;
  }

  trackById(_index: number, item: ProductRatingBreakdown): string {
    return item.id;
  }
}

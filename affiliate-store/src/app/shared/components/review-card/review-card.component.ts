import { ChangeDetectionStrategy, Component, Input } from '@angular/core';
import { ReviewItem } from '../../models/review-item.model';

@Component({
  selector: 'app-review-card',
  templateUrl: './review-card.component.html',
  styleUrl: './review-card.component.scss',
  standalone: false,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ReviewCardComponent {
  @Input({ required: true }) review!: ReviewItem;

  get starIndexes(): number[] {
    return [0, 1, 2, 3, 4];
  }

  get initials(): string {
    return this.review.reviewerName
      .split(' ')
      .map((part) => part[0])
      .slice(0, 2)
      .join('')
      .toUpperCase();
  }
}

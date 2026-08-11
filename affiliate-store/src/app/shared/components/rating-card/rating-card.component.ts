import { ChangeDetectionStrategy, Component, Input } from '@angular/core';

@Component({
  selector: 'app-rating-card',
  templateUrl: './rating-card.component.html',
  styleUrl: './rating-card.component.scss',
  standalone: false,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class RatingCardComponent {
  @Input() rating: number | null = null;
  @Input() reviewCount = 0;

  get filledStars(): number {
    return Math.round(this.rating ?? 0);
  }

  get starIndexes(): number[] {
    return [0, 1, 2, 3, 4];
  }
}

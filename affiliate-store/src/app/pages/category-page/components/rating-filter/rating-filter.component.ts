import { ChangeDetectionStrategy, Component, EventEmitter, Input, Output } from '@angular/core';

@Component({
  selector: 'app-category-rating-filter',
  templateUrl: './rating-filter.component.html',
  styleUrl: './rating-filter.component.scss',
  standalone: false,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class RatingFilterComponent {
  @Input() selectedRating: number | null = null;
  @Output() ratingSelected = new EventEmitter<number | null>();

  readonly ratingOptions = [4, 3, 2, 1];

  select(rating: number): void {
    this.ratingSelected.emit(rating === this.selectedRating ? null : rating);
  }

  starIndexes(rating: number): number[] {
    return Array.from({ length: 5 }, (_, i) => i).map((i) => (i < rating ? 1 : 0));
  }
}

import { Component, Input, OnChanges, SimpleChanges } from '@angular/core';
import { ComparisonWinner } from '../../models/comparison-winner.model';
import { ComparisonService } from '../../services/comparison.service';
import { ToastService } from '../../../../shared/services/toast.service';

/**
 * Shows the algorithmically-determined winner (GET /comparisons/{id}/winner): highest-rated
 * compared product, ties broken by lowest effective price then display order. There is no
 * "select a winner" write endpoint - the recommendation and its reason are computed server-side
 * from real rating/price data, so this card is read-only with a manual refresh action.
 */
@Component({
  selector: 'app-comparison-winner-card',
  templateUrl: './comparison-winner-card.component.html',
  styleUrls: ['./comparison-winner-card.component.scss'],
  standalone: false,
})
export class ComparisonWinnerCardComponent implements OnChanges {
  @Input({ required: true }) comparisonId!: string;

  winner: ComparisonWinner | null = null;
  loading = true;

  constructor(
    private readonly comparisonService: ComparisonService,
    private readonly toast: ToastService,
  ) {}

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['comparisonId'] && this.comparisonId) {
      this.load();
    }
  }

  onRefresh(): void {
    this.load();
  }

  private load(): void {
    this.loading = true;
    this.comparisonService.getWinnerRecommendation(this.comparisonId).subscribe({
      next: (winner) => {
        this.winner = winner;
        this.loading = false;
      },
      error: (error) => {
        this.loading = false;
        this.toast.error(error?.error?.message ?? 'Unable to load the winner recommendation.');
      },
    });
  }
}

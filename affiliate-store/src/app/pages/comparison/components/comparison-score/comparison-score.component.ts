import { ChangeDetectionStrategy, Component, Input } from '@angular/core';

/** Reusable 0-10 score bar (Overall/Performance/Comfort/Durability/Design/Value) - renders nothing when score is absent, since not every compared product has every score set. */
@Component({
  selector: 'app-comparison-score',
  templateUrl: './comparison-score.component.html',
  styleUrl: './comparison-score.component.scss',
  standalone: false,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ComparisonScoreComponent {
  @Input({ required: true }) label!: string;
  @Input() score: number | null = null;

  get percent(): number {
    return this.score != null ? Math.max(0, Math.min(100, (this.score / 10) * 100)) : 0;
  }
}

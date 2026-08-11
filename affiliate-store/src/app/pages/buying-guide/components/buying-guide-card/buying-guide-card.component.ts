import { ChangeDetectionStrategy, Component, Input } from '@angular/core';
import { StoreBuyingGuideSummary } from '../../models/store-buying-guide-summary.model';

@Component({
  selector: 'app-buying-guide-card',
  templateUrl: './buying-guide-card.component.html',
  styleUrl: './buying-guide-card.component.scss',
  standalone: false,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class BuyingGuideCardComponent {
  @Input({ required: true }) guide!: StoreBuyingGuideSummary;

  get starIndexes(): number[] {
    return [0, 1, 2, 3, 4];
  }

  get filledStars(): number {
    return Math.round(this.guide.rating ?? 0);
  }
}

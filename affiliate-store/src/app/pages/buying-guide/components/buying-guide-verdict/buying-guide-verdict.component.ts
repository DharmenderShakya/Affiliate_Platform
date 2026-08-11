import { ChangeDetectionStrategy, Component, Input } from '@angular/core';
import { BuyingGuideExpertReview } from '../../models/buying-guide-expert-review.model';

@Component({
  selector: 'app-buying-guide-verdict',
  templateUrl: './buying-guide-verdict.component.html',
  styleUrl: './buying-guide-verdict.component.scss',
  standalone: false,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class BuyingGuideVerdictComponent {
  @Input() review: BuyingGuideExpertReview | null = null;
}

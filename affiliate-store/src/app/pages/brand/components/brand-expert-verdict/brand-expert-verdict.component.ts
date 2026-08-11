import { ChangeDetectionStrategy, Component, Input } from '@angular/core';
import { BrandExpertReview } from '../../models/brand-expert-review.model';

@Component({
  selector: 'app-brand-expert-verdict',
  templateUrl: './brand-expert-verdict.component.html',
  styleUrl: './brand-expert-verdict.component.scss',
  standalone: false,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class BrandExpertVerdictComponent {
  @Input() review: BrandExpertReview | null = null;
}

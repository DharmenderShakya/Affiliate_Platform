import { ChangeDetectionStrategy, Component, Input } from '@angular/core';
import { ProductExpertReview } from '../../models/product-expert-review.model';

@Component({
  selector: 'app-expert-verdict',
  templateUrl: './expert-verdict.component.html',
  styleUrl: './expert-verdict.component.scss',
  standalone: false,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ExpertVerdictComponent {
  @Input() review: ProductExpertReview | null = null;
}

import { ChangeDetectionStrategy, Component, Input } from '@angular/core';
import { ProsConsItem } from '../../../../shared/models/pros-cons-item.model';
import { Brand } from '../../models/brand.model';
import { BrandExpertReview } from '../../models/brand-expert-review.model';

@Component({
  selector: 'app-brand-reviews-section',
  templateUrl: './brand-reviews-section.component.html',
  standalone: false,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class BrandReviewsSectionComponent {
  @Input({ required: true }) brand!: Brand;
  @Input() expertReview: BrandExpertReview | null = null;
  @Input() prosAndCons: ProsConsItem[] = [];
  @Input() slug = '';

  get pros(): ProsConsItem[] {
    return this.prosAndCons.filter((item) => item.type === 'PRO');
  }

  get cons(): ProsConsItem[] {
    return this.prosAndCons.filter((item) => item.type === 'CON');
  }
}

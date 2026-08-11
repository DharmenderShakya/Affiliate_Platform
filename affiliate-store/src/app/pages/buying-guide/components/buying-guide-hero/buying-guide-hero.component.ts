import { ChangeDetectionStrategy, Component, Input } from '@angular/core';
import { StoreBuyingGuideDetail } from '../../models/store-buying-guide-detail.model';

@Component({
  selector: 'app-buying-guide-hero',
  templateUrl: './buying-guide-hero.component.html',
  styleUrl: './buying-guide-hero.component.scss',
  standalone: false,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class BuyingGuideHeroComponent {
  @Input({ required: true }) guide!: StoreBuyingGuideDetail;
  /** Average of the guide's recommended products' ratings - computed by the parent, since the guide itself has no top-level rating. */
  @Input() rating: number | null = null;

  get starIndexes(): number[] {
    return [0, 1, 2, 3, 4];
  }

  get filledStars(): number {
    return Math.round(this.rating ?? 0);
  }
}

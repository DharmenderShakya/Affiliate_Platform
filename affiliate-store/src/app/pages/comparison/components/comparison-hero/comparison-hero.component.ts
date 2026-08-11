import { ChangeDetectionStrategy, Component, Input } from '@angular/core';
import { StoreComparisonDetail } from '../../models/store-comparison-detail.model';

@Component({
  selector: 'app-comparison-hero',
  templateUrl: './comparison-hero.component.html',
  styleUrl: './comparison-hero.component.scss',
  standalone: false,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ComparisonHeroComponent {
  @Input({ required: true }) comparison!: StoreComparisonDetail;

  trackByProductId(_index: number, view: { id: string }): string {
    return view.id;
  }
}

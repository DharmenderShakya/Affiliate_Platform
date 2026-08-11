import { ChangeDetectionStrategy, Component, Input } from '@angular/core';
import { Brand } from '../../models/brand.model';

@Component({
  selector: 'app-brand-statistics',
  templateUrl: './brand-statistics.component.html',
  styleUrl: './brand-statistics.component.scss',
  standalone: false,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class BrandStatisticsComponent {
  @Input({ required: true }) brand!: Brand;
  @Input() productCount = 0;
  @Input() categoryCount = 0;

  get yearsInBusiness(): number | null {
    if (!this.brand.foundedYear) {
      return null;
    }
    return new Date().getFullYear() - this.brand.foundedYear;
  }
}

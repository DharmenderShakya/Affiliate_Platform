import { ChangeDetectionStrategy, Component, Input } from '@angular/core';
import { StoreBrandSummary } from '../../../../shared/models/store-brand-summary.model';

@Component({
  selector: 'app-brand-card',
  templateUrl: './brand-card.component.html',
  styleUrl: './brand-card.component.scss',
  standalone: false,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class BrandCardComponent {
  @Input({ required: true }) brand!: StoreBrandSummary;
}

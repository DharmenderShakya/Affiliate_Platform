import { ChangeDetectionStrategy, Component, Input } from '@angular/core';
import { StoreContentSummary } from '../../../../shared/models/store-content-summary.model';

@Component({
  selector: 'app-brand-comparisons',
  templateUrl: './brand-comparisons.component.html',
  standalone: false,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class BrandComparisonsComponent {
  @Input() comparisons: StoreContentSummary[] = [];
}

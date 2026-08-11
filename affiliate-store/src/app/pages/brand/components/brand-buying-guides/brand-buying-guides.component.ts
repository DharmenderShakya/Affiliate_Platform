import { ChangeDetectionStrategy, Component, Input } from '@angular/core';
import { StoreContentSummary } from '../../../../shared/models/store-content-summary.model';

@Component({
  selector: 'app-brand-buying-guides',
  templateUrl: './brand-buying-guides.component.html',
  standalone: false,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class BrandBuyingGuidesComponent {
  @Input() guides: StoreContentSummary[] = [];
}

import { ChangeDetectionStrategy, Component, Input } from '@angular/core';
import { StoreBuyingGuideSummary } from '../../models/store-buying-guide-summary.model';

@Component({
  selector: 'app-related-buying-guides',
  templateUrl: './related-buying-guides.component.html',
  standalone: false,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class RelatedBuyingGuidesComponent {
  @Input() guides: StoreBuyingGuideSummary[] = [];
  @Input() title = 'Related Buying Guides';

  trackById(_index: number, guide: StoreBuyingGuideSummary): string {
    return guide.id;
  }
}

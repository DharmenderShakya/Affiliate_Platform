import { ChangeDetectionStrategy, Component, Input } from '@angular/core';
import { StoreComparisonSummary } from '../../models/store-comparison-summary.model';

@Component({
  selector: 'app-related-comparisons',
  templateUrl: './related-comparisons.component.html',
  standalone: false,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class RelatedComparisonsComponent {
  @Input() comparisons: StoreComparisonSummary[] = [];
  @Input() title = 'Related Comparisons';

  trackById(_index: number, comparison: StoreComparisonSummary): string {
    return comparison.id;
  }
}

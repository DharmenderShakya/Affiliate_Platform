import { Component, Input } from '@angular/core';
import { StoreContentSummary } from '../../../../shared/models/store-content-summary.model';

@Component({
  selector: 'app-comparison-section',
  templateUrl: './comparison-section.component.html',
  styleUrl: './comparison-section.component.scss',
  standalone: false,
})
export class ComparisonSectionComponent {
  @Input() comparisons: StoreContentSummary[] = [];
  @Input() loading = false;

  readonly skeletonItems = Array.from({ length: 4 });
}

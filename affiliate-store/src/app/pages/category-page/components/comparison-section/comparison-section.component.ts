import { ChangeDetectionStrategy, Component, Input } from '@angular/core';
import { CategoryPageSectionView } from '../../models/category-page-section.model';

@Component({
  selector: 'app-category-comparisons',
  templateUrl: './comparison-section.component.html',
  standalone: false,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ComparisonSectionComponent {
  @Input({ required: true }) section!: CategoryPageSectionView;
}

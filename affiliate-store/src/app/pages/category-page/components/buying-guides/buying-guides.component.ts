import { ChangeDetectionStrategy, Component, Input } from '@angular/core';
import { CategoryPageSectionView } from '../../models/category-page-section.model';

@Component({
  selector: 'app-category-buying-guides',
  templateUrl: './buying-guides.component.html',
  standalone: false,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class BuyingGuidesComponent {
  @Input({ required: true }) section!: CategoryPageSectionView;
}

import { ChangeDetectionStrategy, Component, Input } from '@angular/core';
import { CategoryPageSectionView } from '../../models/category-page-section.model';

@Component({
  selector: 'app-category-latest-blogs',
  templateUrl: './latest-blogs.component.html',
  standalone: false,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class LatestBlogsComponent {
  @Input({ required: true }) section!: CategoryPageSectionView;
}

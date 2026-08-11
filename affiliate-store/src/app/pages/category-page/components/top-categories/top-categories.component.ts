import { ChangeDetectionStrategy, Component, Input } from '@angular/core';
import { CategoryPageSectionView } from '../../models/category-page-section.model';

@Component({
  selector: 'app-category-top-categories',
  templateUrl: './top-categories.component.html',
  styleUrl: './top-categories.component.scss',
  standalone: false,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class TopCategoriesComponent {
  @Input({ required: true }) section!: CategoryPageSectionView;

  trackById(_index: number, category: { id: string }): string {
    return category.id;
  }
}

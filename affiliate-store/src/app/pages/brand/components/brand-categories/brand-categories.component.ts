import { ChangeDetectionStrategy, Component, Input } from '@angular/core';
import { StoreCategorySummary } from '../../../../shared/models/store-category-summary.model';

@Component({
  selector: 'app-brand-categories',
  templateUrl: './brand-categories.component.html',
  styleUrl: './brand-categories.component.scss',
  standalone: false,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class BrandCategoriesComponent {
  @Input() categories: StoreCategorySummary[] = [];

  trackById(_index: number, category: StoreCategorySummary): string {
    return category.id;
  }
}

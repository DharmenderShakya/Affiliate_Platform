import { ChangeDetectionStrategy, Component, Input } from '@angular/core';
import { StoreCategorySummary } from '../../../../shared/models/store-category-summary.model';

/**
 * Fulfils both the "Category" and "Sub Category" sidebar filters. Since the
 * page is already scoped to one category via the route, narrowing further
 * means navigating to a sub-category's own page rather than adding a query
 * param the backend doesn't support - every sub-category is just another
 * category with its own dynamic /category/:slug page.
 */
@Component({
  selector: 'app-category-subcategory-filter',
  templateUrl: './subcategory-filter.component.html',
  styleUrl: './subcategory-filter.component.scss',
  standalone: false,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class SubcategoryFilterComponent {
  @Input() subCategories: StoreCategorySummary[] = [];

  trackById(_index: number, category: StoreCategorySummary): string {
    return category.id;
  }
}

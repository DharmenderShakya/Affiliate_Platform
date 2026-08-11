import { ChangeDetectionStrategy, Component, Input } from '@angular/core';
import { StoreCategorySummary } from '../../../shared/models/store-category-summary.model';

/** Rich "no results" state for the search page — echoes the query and points at real, already-fetched categories (never mock data). */
@Component({
  selector: 'app-search-empty',
  templateUrl: './search-empty.component.html',
  styleUrl: './search-empty.component.scss',
  standalone: false,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class SearchEmptyComponent {
  @Input() query = '';
  @Input() categories: StoreCategorySummary[] = [];
  @Input() hasActiveFilters = false;

  get popularCategories(): StoreCategorySummary[] {
    return [...this.categories].sort((a, b) => b.productCount - a.productCount).slice(0, 6);
  }
}

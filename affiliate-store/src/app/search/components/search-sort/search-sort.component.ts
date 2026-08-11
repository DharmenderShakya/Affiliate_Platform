import { ChangeDetectionStrategy, Component, EventEmitter, Input, Output } from '@angular/core';
import { DEFAULT_SEARCH_SORT } from '../../models/search-query-params.model';
import { SEARCH_SORT_OPTIONS, SearchSortOption } from '../../models/search-filters.model';
import { SearchContentTypeFilter } from '../../models/search-result-type.model';

/**
 * Sort dropdown whose option list depends on the active content type — each
 * backend endpoint (products/blogs/comparisons/buying-guides) supports its
 * own distinct set of named sort keys, and brands/categories sort
 * client-side. Hidden entirely for type='all' since mixing sort orders
 * across six different content types has no coherent meaning.
 */
@Component({
  selector: 'app-search-sort',
  templateUrl: './search-sort.component.html',
  styleUrl: './search-sort.component.scss',
  standalone: false,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class SearchSortComponent {
  @Input() type: SearchContentTypeFilter = 'all';
  @Input() sort: string = DEFAULT_SEARCH_SORT;

  @Output() sortChange = new EventEmitter<string>();

  get options(): SearchSortOption[] {
    return this.type === 'all' ? [] : SEARCH_SORT_OPTIONS[this.type];
  }

  onChange(value: string): void {
    this.sortChange.emit(value);
  }
}

import { ChangeDetectionStrategy, Component, EventEmitter, Input, Output } from '@angular/core';
import { CONTENT_TYPE_OPTIONS, ContentTypeOption, SearchContentTypeFilter } from '../../models/search-result-type.model';

/** The "All / Products / Brands / Categories / Blogs / Buying Guides / Comparisons" content-type tab strip. */
@Component({
  selector: 'app-search-filters',
  templateUrl: './search-filters.component.html',
  styleUrl: './search-filters.component.scss',
  standalone: false,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class SearchFiltersComponent {
  @Input() active: SearchContentTypeFilter = 'all';
  /** Per-tab result counts, when known (only fully populated in the aggregate "all" view). */
  @Input() counts: Partial<Record<SearchContentTypeFilter, number>> = {};

  @Output() typeSelected = new EventEmitter<SearchContentTypeFilter>();

  readonly options: ContentTypeOption[] = CONTENT_TYPE_OPTIONS;

  select(value: SearchContentTypeFilter): void {
    if (value !== this.active) {
      this.typeSelected.emit(value);
    }
  }

  countFor(option: ContentTypeOption): number | null {
    return this.counts[option.value] ?? null;
  }
}

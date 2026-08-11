import { Component, EventEmitter, Input, Output } from '@angular/core';
import { Comparison } from '../../models/comparison.model';
import { ComparisonSort, ComparisonSortField } from '../../models/comparison-sort.model';

/** Sortable/paginated listing table for the Comparison List page. */
@Component({
  selector: 'app-comparison-list-table',
  templateUrl: './comparison-list-table.component.html',
  styleUrls: ['./comparison-list-table.component.scss'],
  standalone: false,
})
export class ComparisonListTableComponent {
  @Input() comparisons: Comparison[] = [];
  @Input() loading = false;
  @Input({ required: true }) sort!: ComparisonSort;

  @Output() readonly sortChange = new EventEmitter<ComparisonSort>();
  @Output() readonly view = new EventEmitter<Comparison>();
  @Output() readonly edit = new EventEmitter<Comparison>();
  @Output() readonly deleteRequested = new EventEmitter<Comparison>();
  @Output() readonly featureToggled = new EventEmitter<Comparison>();

  readonly skeletonRows = Array.from({ length: 6 });

  onSortBy(field: ComparisonSortField): void {
    const direction = this.sort.field === field && this.sort.direction === 'asc' ? 'desc' : 'asc';
    this.sortChange.emit({ field, direction });
  }

  sortIcon(field: ComparisonSortField): string {
    if (this.sort.field !== field) {
      return 'bi-arrow-down-up text-muted';
    }
    return this.sort.direction === 'asc' ? 'bi-sort-alpha-down' : 'bi-sort-alpha-up';
  }
}

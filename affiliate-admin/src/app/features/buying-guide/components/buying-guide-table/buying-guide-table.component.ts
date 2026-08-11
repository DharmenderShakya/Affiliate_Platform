import { Component, EventEmitter, Input, Output } from '@angular/core';
import { BuyingGuide } from '../../models/buying-guide.model';
import { BuyingGuideSort, BuyingGuideSortField } from '../../models/buying-guide-sort.model';

@Component({
  selector: 'app-buying-guide-table',
  templateUrl: './buying-guide-table.component.html',
  styleUrls: ['./buying-guide-table.component.scss'],
  standalone: false,
})
export class BuyingGuideTableComponent {
  @Input() guides: BuyingGuide[] = [];
  @Input() loading = false;
  @Input({ required: true }) sort!: BuyingGuideSort;

  @Output() readonly sortChange = new EventEmitter<BuyingGuideSort>();
  @Output() readonly view = new EventEmitter<BuyingGuide>();
  @Output() readonly edit = new EventEmitter<BuyingGuide>();
  @Output() readonly deleteRequested = new EventEmitter<BuyingGuide>();
  @Output() readonly featureToggled = new EventEmitter<BuyingGuide>();

  readonly skeletonRows = Array.from({ length: 6 });

  onSortBy(field: BuyingGuideSortField): void {
    const direction = this.sort.field === field && this.sort.direction === 'asc' ? 'desc' : 'asc';
    this.sortChange.emit({ field, direction });
  }

  sortIcon(field: BuyingGuideSortField): string {
    if (this.sort.field !== field) {
      return 'bi-arrow-down-up text-muted';
    }
    return this.sort.direction === 'asc' ? 'bi-sort-alpha-down' : 'bi-sort-alpha-up';
  }
}

import { Component, EventEmitter, Input, Output } from '@angular/core';
import { Brand } from '../../models/brand.model';
import { BrandSort, BrandSortField } from '../../models/brand-sort.model';

@Component({
  selector: 'app-brand-table',
  templateUrl: './brand-table.component.html',
  styleUrls: ['./brand-table.component.scss'],
  standalone: false,
})
export class BrandTableComponent {
  @Input() brands: Brand[] = [];
  @Input({ required: true }) sort!: BrandSort;
  @Input() busyId: string | null = null;

  @Output() readonly sortChange = new EventEmitter<BrandSort>();
  @Output() readonly view = new EventEmitter<Brand>();
  @Output() readonly edit = new EventEmitter<Brand>();
  @Output() readonly deleteRequested = new EventEmitter<Brand>();
  @Output() readonly toggleStatus = new EventEmitter<Brand>();

  onSortBy(field: BrandSortField): void {
    const direction = this.sort.field === field && this.sort.direction === 'asc' ? 'desc' : 'asc';
    this.sortChange.emit({ field, direction });
  }

  sortIcon(field: BrandSortField): string {
    if (this.sort.field !== field) {
      return 'bi-arrow-down-up text-muted';
    }
    return this.sort.direction === 'asc' ? 'bi-sort-alpha-down' : 'bi-sort-alpha-up';
  }
}

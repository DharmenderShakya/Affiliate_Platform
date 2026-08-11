import { Component, EventEmitter, Input, Output } from '@angular/core';
import { Category } from '../../models/category.model';
import { CategorySort, CategorySortField } from '../../models/category-sort.model';

@Component({
  selector: 'app-category-table',
  templateUrl: './category-table.component.html',
  styleUrls: ['./category-table.component.scss'],
  standalone: false,
})
export class CategoryTableComponent {
  @Input() categories: Category[] = [];
  @Input({ required: true }) sort!: CategorySort;
  @Input() busyId: string | null = null;

  @Output() readonly sortChange = new EventEmitter<CategorySort>();
  @Output() readonly view = new EventEmitter<Category>();
  @Output() readonly edit = new EventEmitter<Category>();
  @Output() readonly deleteRequested = new EventEmitter<Category>();
  @Output() readonly toggleStatus = new EventEmitter<Category>();

  onSortBy(field: CategorySortField): void {
    const direction = this.sort.field === field && this.sort.direction === 'asc' ? 'desc' : 'asc';
    this.sortChange.emit({ field, direction });
  }

  sortIcon(field: CategorySortField): string {
    if (this.sort.field !== field) {
      return 'bi-arrow-down-up text-muted';
    }
    return this.sort.direction === 'asc' ? 'bi-sort-alpha-down' : 'bi-sort-alpha-up';
  }
}

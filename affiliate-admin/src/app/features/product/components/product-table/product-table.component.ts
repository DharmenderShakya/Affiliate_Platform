import { Component, EventEmitter, Input, Output } from '@angular/core';
import { Product } from '../../models/product.model';
import { ProductSort, ProductSortField } from '../../models/product-sort.model';

@Component({
  selector: 'app-product-table',
  templateUrl: './product-table.component.html',
  styleUrls: ['./product-table.component.scss'],
  standalone: false,
})
export class ProductTableComponent {
  @Input() products: Product[] = [];
  @Input({ required: true }) sort!: ProductSort;
  @Input() activeBusyId: string | null = null;
  @Input() publishBusyId: string | null = null;

  @Output() readonly sortChange = new EventEmitter<ProductSort>();
  @Output() readonly view = new EventEmitter<Product>();
  @Output() readonly edit = new EventEmitter<Product>();
  @Output() readonly deleteRequested = new EventEmitter<Product>();
  @Output() readonly toggleActive = new EventEmitter<Product>();
  @Output() readonly togglePublished = new EventEmitter<Product>();

  onSortBy(field: ProductSortField): void {
    const direction = this.sort.field === field && this.sort.direction === 'asc' ? 'desc' : 'asc';
    this.sortChange.emit({ field, direction });
  }

  sortIcon(field: ProductSortField): string {
    if (this.sort.field !== field) {
      return 'bi-arrow-down-up text-muted';
    }
    return this.sort.direction === 'asc' ? 'bi-sort-alpha-down' : 'bi-sort-alpha-up';
  }
}

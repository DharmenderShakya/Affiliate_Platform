import { ChangeDetectionStrategy, Component, EventEmitter, Input, Output } from '@angular/core';
import { DEFAULT_SORT } from '../../models/sort-option.model';

@Component({
  selector: 'app-product-toolbar',
  templateUrl: './product-toolbar.component.html',
  styleUrl: './product-toolbar.component.scss',
  standalone: false,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ProductToolbarComponent {
  @Input() totalElements = 0;
  @Input() loading = false;
  @Input() sort: string = DEFAULT_SORT;

  @Output() sortChange = new EventEmitter<string>();
  @Output() openFilters = new EventEmitter<void>();
}

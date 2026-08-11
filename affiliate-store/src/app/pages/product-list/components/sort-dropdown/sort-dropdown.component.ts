import { ChangeDetectionStrategy, Component, EventEmitter, Input, Output } from '@angular/core';
import { DEFAULT_SORT, PRODUCT_SORT_OPTIONS, SortOption } from '../../models/sort-option.model';

@Component({
  selector: 'app-sort-dropdown',
  templateUrl: './sort-dropdown.component.html',
  styleUrl: './sort-dropdown.component.scss',
  standalone: false,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class SortDropdownComponent {
  @Input() sort: string = DEFAULT_SORT;
  @Output() sortChange = new EventEmitter<string>();

  readonly options: SortOption[] = PRODUCT_SORT_OPTIONS;

  onChange(value: string): void {
    this.sortChange.emit(value);
  }
}

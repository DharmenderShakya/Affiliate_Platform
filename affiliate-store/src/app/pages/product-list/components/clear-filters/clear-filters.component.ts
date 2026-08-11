import { ChangeDetectionStrategy, Component, EventEmitter, Input, Output } from '@angular/core';

@Component({
  selector: 'app-clear-filters',
  templateUrl: './clear-filters.component.html',
  styleUrl: './clear-filters.component.scss',
  standalone: false,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ClearFiltersComponent {
  @Input() hasActiveFilters = false;
  @Output() cleared = new EventEmitter<void>();
}

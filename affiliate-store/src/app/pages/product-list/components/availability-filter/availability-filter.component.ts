import { ChangeDetectionStrategy, Component, EventEmitter, Input, Output } from '@angular/core';
import { Availability } from '../../models/product-filter.model';

@Component({
  selector: 'app-availability-filter',
  templateUrl: './availability-filter.component.html',
  styleUrl: './availability-filter.component.scss',
  standalone: false,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class AvailabilityFilterComponent {
  @Input() selected: Availability | null = null;
  @Output() availabilitySelected = new EventEmitter<Availability | null>();

  select(value: Availability): void {
    this.availabilitySelected.emit(value === this.selected ? null : value);
  }
}

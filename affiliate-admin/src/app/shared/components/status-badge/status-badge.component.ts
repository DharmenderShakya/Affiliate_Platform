import { Component, Input } from '@angular/core';

@Component({
  selector: 'app-status-badge',
  templateUrl: './status-badge.component.html',
  styleUrls: ['./status-badge.component.scss'],
  standalone: false,
})
export class StatusBadgeComponent {
  @Input({ required: true }) active = false;
  @Input() activeLabel = 'Active';
  @Input() inactiveLabel = 'Inactive';
}

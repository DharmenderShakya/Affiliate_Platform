import { Component, Input } from '@angular/core';

@Component({
  selector: 'app-empty-state',
  templateUrl: './empty-state.component.html',
  styleUrl: './empty-state.component.scss',
  standalone: false,
})
export class EmptyStateComponent {
  @Input() icon = 'bi-inbox';
  @Input() message = 'Nothing to show here yet.';
}

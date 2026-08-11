import { Component, Input } from '@angular/core';
import { StoreContentSummary } from '../../../../shared/models/store-content-summary.model';

@Component({
  selector: 'app-buying-guides',
  templateUrl: './buying-guides.component.html',
  styleUrl: './buying-guides.component.scss',
  standalone: false,
})
export class BuyingGuidesComponent {
  @Input() guides: StoreContentSummary[] = [];
  @Input() loading = false;

  readonly skeletonItems = Array.from({ length: 4 });
}

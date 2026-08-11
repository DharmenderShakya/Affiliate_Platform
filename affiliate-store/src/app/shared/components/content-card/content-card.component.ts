import { Component, Input } from '@angular/core';
import { StoreContentSummary } from '../../models/store-content-summary.model';

/**
 * Shared preview card for editorial content (blogs, buying guides,
 * comparisons) — they're structurally identical, so one card covers all
 * of them with a caller-supplied route prefix/label.
 */
@Component({
  selector: 'app-content-card',
  templateUrl: './content-card.component.html',
  styleUrl: './content-card.component.scss',
  standalone: false,
})
export class ContentCardComponent {
  @Input({ required: true }) item!: StoreContentSummary;
  @Input({ required: true }) routePrefix!: string;
  @Input() readLabel = 'Read More';
}

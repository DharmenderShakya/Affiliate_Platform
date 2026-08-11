import { Component, Input } from '@angular/core';
import { StoreCategorySummary } from '../../../../shared/models/store-category-summary.model';

@Component({
  selector: 'app-top-categories',
  templateUrl: './top-categories.component.html',
  styleUrl: './top-categories.component.scss',
  standalone: false,
})
export class TopCategoriesComponent {
  @Input() categories: StoreCategorySummary[] = [];
  @Input() loading = false;

  readonly skeletonItems = Array.from({ length: 8 });
}

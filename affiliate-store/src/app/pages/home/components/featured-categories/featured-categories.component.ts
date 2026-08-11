import { Component, Input } from '@angular/core';
import { StoreCategorySummary } from '../../../../shared/models/store-category-summary.model';

@Component({
  selector: 'app-featured-categories',
  templateUrl: './featured-categories.component.html',
  styleUrl: './featured-categories.component.scss',
  standalone: false,
})
export class FeaturedCategoriesComponent {
  @Input() categories: StoreCategorySummary[] = [];
  @Input() loading = false;

  readonly skeletonItems = Array.from({ length: 6 });
}

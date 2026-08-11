import { ChangeDetectionStrategy, Component, EventEmitter, Input, Output } from '@angular/core';
import { StoreCategorySummary } from '../../../../shared/models/store-category-summary.model';

@Component({
  selector: 'app-category-filter',
  templateUrl: './category-filter.component.html',
  styleUrl: './category-filter.component.scss',
  standalone: false,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class CategoryFilterComponent {
  @Input() categories: StoreCategorySummary[] = [];
  @Input() selectedSlug: string | null = null;
  @Output() categorySelected = new EventEmitter<string | null>();

  get topLevelCategories(): StoreCategorySummary[] {
    return this.categories.filter((category) => !category.parentId);
  }

  get selectedCategory(): StoreCategorySummary | null {
    return this.categories.find((category) => category.slug === this.selectedSlug) ?? null;
  }

  /** Sub-categories of whichever top-level category is currently selected (or of the selected sub-category's parent). */
  get subCategories(): StoreCategorySummary[] {
    const selected = this.selectedCategory;
    if (!selected) {
      return [];
    }
    const parentId = selected.parentId ?? selected.id;
    return this.categories.filter((category) => category.parentId === parentId);
  }

  select(slug: string | null): void {
    this.categorySelected.emit(slug === this.selectedSlug ? null : slug);
  }

  trackBySlug(_index: number, category: StoreCategorySummary): string {
    return category.slug;
  }
}

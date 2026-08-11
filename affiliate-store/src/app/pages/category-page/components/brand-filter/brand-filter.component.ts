import { ChangeDetectionStrategy, Component, EventEmitter, Input, Output } from '@angular/core';
import { StoreBrandSummary } from '../../../../shared/models/store-brand-summary.model';

@Component({
  selector: 'app-category-brand-filter',
  templateUrl: './brand-filter.component.html',
  styleUrl: './brand-filter.component.scss',
  standalone: false,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class BrandFilterComponent {
  @Input() brands: StoreBrandSummary[] = [];
  @Input() selectedSlug: string | null = null;
  @Output() brandSelected = new EventEmitter<string | null>();

  searchTerm = '';

  get filteredBrands(): StoreBrandSummary[] {
    if (!this.searchTerm.trim()) {
      return this.brands;
    }
    const term = this.searchTerm.trim().toLowerCase();
    return this.brands.filter((brand) => brand.name.toLowerCase().includes(term));
  }

  select(slug: string): void {
    this.brandSelected.emit(slug === this.selectedSlug ? null : slug);
  }

  trackBySlug(_index: number, brand: StoreBrandSummary): string {
    return brand.slug;
  }
}

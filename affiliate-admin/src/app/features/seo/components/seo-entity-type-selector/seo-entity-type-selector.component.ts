import { Component, EventEmitter, Input, Output } from '@angular/core';
import { SEO_ENTITY_TYPE_LABELS, SeoManagedEntityType } from '../../models/seo-metadata.model';

interface EntityTypeOption {
  value: SeoManagedEntityType;
  label: string;
  icon: string;
}

const OPTIONS: EntityTypeOption[] = [
  { value: 'PRODUCT', label: SEO_ENTITY_TYPE_LABELS.PRODUCT, icon: 'bi-box-seam' },
  { value: 'CATEGORY', label: SEO_ENTITY_TYPE_LABELS.CATEGORY, icon: 'bi-tags' },
  { value: 'BRAND', label: SEO_ENTITY_TYPE_LABELS.BRAND, icon: 'bi-award' },
  { value: 'BLOG_ARTICLE', label: SEO_ENTITY_TYPE_LABELS.BLOG_ARTICLE, icon: 'bi-file-text' },
  { value: 'BUYING_GUIDE', label: SEO_ENTITY_TYPE_LABELS.BUYING_GUIDE, icon: 'bi-compass' },
  { value: 'COMPARISON', label: SEO_ENTITY_TYPE_LABELS.COMPARISON, icon: 'bi-columns-gap' },
];

/** Segmented control for picking which managed entity type to browse in the SEO dashboard. */
@Component({
  selector: 'app-seo-entity-type-selector',
  templateUrl: './seo-entity-type-selector.component.html',
  styleUrls: ['./seo-entity-type-selector.component.scss'],
  standalone: false,
})
export class SeoEntityTypeSelectorComponent {
  @Input({ required: true }) selected!: SeoManagedEntityType;
  @Output() readonly selectedChange = new EventEmitter<SeoManagedEntityType>();

  readonly options = OPTIONS;

  onSelect(value: SeoManagedEntityType): void {
    if (value !== this.selected) {
      this.selectedChange.emit(value);
    }
  }
}

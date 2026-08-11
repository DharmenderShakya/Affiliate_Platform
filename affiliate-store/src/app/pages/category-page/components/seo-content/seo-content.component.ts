import { ChangeDetectionStrategy, Component, Input } from '@angular/core';
import { CategoryPageSectionView } from '../../models/category-page-section.model';

/** Renders admin-authored rich-text SEO copy - Angular sanitizes [innerHTML] by default, so no DomSanitizer bypass is needed or used here. */
@Component({
  selector: 'app-category-seo-content',
  templateUrl: './seo-content.component.html',
  styleUrl: './seo-content.component.scss',
  standalone: false,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class SeoContentComponent {
  @Input({ required: true }) section!: CategoryPageSectionView;
}

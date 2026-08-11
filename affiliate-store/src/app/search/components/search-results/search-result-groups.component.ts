import { ChangeDetectionStrategy, Component, Input } from '@angular/core';
import { StoreBrandSummary } from '../../../shared/models/store-brand-summary.model';
import { StoreCategorySummary } from '../../../shared/models/store-category-summary.model';
import { StoreBlogSummary } from '../../../pages/blog/models/store-blog-summary.model';
import { StoreBuyingGuideSummary } from '../../../pages/buying-guide/models/store-buying-guide-summary.model';
import { StoreComparisonSummary } from '../../../pages/comparison/models/store-comparison-summary.model';
import { SearchResponse, SearchResultGroup } from '../../models/search-response.model';
import { SearchContentTypeFilter } from '../../models/search-result-type.model';

/**
 * Renders the grouped result sections (Products/Brands/Categories/Blogs/
 * Buying Guides/Comparisons). Each section only renders when its group is
 * non-null and has at least one item — a type never returned by the
 * backend for this query simply doesn't appear (spec: "Do not assume all
 * result types will always be returned").
 *
 * Named app-search-result-groups (not app-search-results) to avoid a class
 * name collision with the routed page component (pages/search-results) —
 * this is the "search-results" presentational piece the phase spec asks for.
 */
@Component({
  selector: 'app-search-result-groups',
  templateUrl: './search-result-groups.component.html',
  styleUrl: './search-result-groups.component.scss',
  standalone: false,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class SearchResultGroupsComponent {
  @Input({ required: true }) response!: SearchResponse;
  @Input() activeType: SearchContentTypeFilter = 'all';
  @Input() brands: StoreBrandSummary[] = [];

  get isAggregate(): boolean {
    return this.activeType === 'all';
  }

  hasMore<T>(group: SearchResultGroup<T> | null): boolean {
    return this.isAggregate && !!group && group.totalElements > group.items.length;
  }

  trackByBrandId(_index: number, brand: StoreBrandSummary): string {
    return brand.id;
  }

  trackByCategoryId(_index: number, category: StoreCategorySummary): string {
    return category.id;
  }

  trackByBlogId(_index: number, blog: StoreBlogSummary): string {
    return blog.id;
  }

  trackByGuideId(_index: number, guide: StoreBuyingGuideSummary): string {
    return guide.id;
  }

  trackByComparisonId(_index: number, comparison: StoreComparisonSummary): string {
    return comparison.id;
  }
}

import { ChangeDetectionStrategy, Component, Input } from '@angular/core';
import { BlogCategorySummary } from '../../models/blog-category-summary.model';
import { BlogTagSummary } from '../../models/blog-tag-summary.model';
import { StoreBlogSummary } from '../../models/store-blog-summary.model';

/** Categories/tags/popular-posts widget block, reused on both the blog list page and blog detail page's sidebar column. */
@Component({
  selector: 'app-blog-sidebar',
  templateUrl: './blog-sidebar.component.html',
  styleUrl: './blog-sidebar.component.scss',
  standalone: false,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class BlogSidebarComponent {
  @Input() categories: BlogCategorySummary[] = [];
  @Input() tags: BlogTagSummary[] = [];
  @Input() popularBlogs: StoreBlogSummary[] = [];

  trackByCategoryId(_index: number, category: BlogCategorySummary): string {
    return category.categoryId;
  }

  trackByTagId(_index: number, tag: BlogTagSummary): string {
    return tag.tagId;
  }

  trackByBlogId(_index: number, blog: StoreBlogSummary): string {
    return blog.id;
  }
}

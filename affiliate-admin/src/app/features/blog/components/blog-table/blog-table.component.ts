import { Component, EventEmitter, Input, Output } from '@angular/core';
import { BlogArticle, BlogArticleStatus } from '../../models/blog-article.model';
import { BlogSort, BlogSortField } from '../../models/blog-sort.model';

const STATUS_BADGE_CLASS: Record<BlogArticleStatus, string> = {
  DRAFT: 'text-bg-secondary',
  IN_REVIEW: 'text-bg-warning',
  SCHEDULED: 'text-bg-info',
  PUBLISHED: 'text-bg-success',
};

const STATUS_LABEL: Record<BlogArticleStatus, string> = {
  DRAFT: 'Draft',
  IN_REVIEW: 'In Review',
  SCHEDULED: 'Scheduled',
  PUBLISHED: 'Published',
};

@Component({
  selector: 'app-blog-table',
  templateUrl: './blog-table.component.html',
  styleUrls: ['./blog-table.component.scss'],
  standalone: false,
})
export class BlogTableComponent {
  @Input() articles: BlogArticle[] = [];
  @Input({ required: true }) sort!: BlogSort;

  @Output() readonly sortChange = new EventEmitter<BlogSort>();
  @Output() readonly view = new EventEmitter<BlogArticle>();
  @Output() readonly edit = new EventEmitter<BlogArticle>();
  @Output() readonly deleteRequested = new EventEmitter<BlogArticle>();

  onSortBy(field: BlogSortField): void {
    const direction = this.sort.field === field && this.sort.direction === 'asc' ? 'desc' : 'asc';
    this.sortChange.emit({ field, direction });
  }

  sortIcon(field: BlogSortField): string {
    if (this.sort.field !== field) {
      return 'bi-arrow-down-up text-muted';
    }
    return this.sort.direction === 'asc' ? 'bi-sort-alpha-down' : 'bi-sort-alpha-up';
  }

  statusBadgeClass(status: BlogArticleStatus): string {
    return STATUS_BADGE_CLASS[status];
  }

  statusLabel(status: BlogArticleStatus): string {
    return STATUS_LABEL[status];
  }
}

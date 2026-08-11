import { ChangeDetectionStrategy, Component, Input } from '@angular/core';
import { StoreBlogSummary } from '../../models/store-blog-summary.model';

@Component({
  selector: 'app-related-blogs',
  templateUrl: './related-blogs.component.html',
  standalone: false,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class RelatedBlogsComponent {
  @Input() blogs: StoreBlogSummary[] = [];
  @Input() title = 'Related Blogs';

  trackById(_index: number, blog: StoreBlogSummary): string {
    return blog.id;
  }
}

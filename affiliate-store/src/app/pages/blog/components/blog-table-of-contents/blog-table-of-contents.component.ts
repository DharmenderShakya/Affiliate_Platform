import { ChangeDetectionStrategy, Component, Input } from '@angular/core';
import { BlogTocEntry } from '../../models/blog-toc-entry.model';

@Component({
  selector: 'app-blog-table-of-contents',
  templateUrl: './blog-table-of-contents.component.html',
  styleUrl: './blog-table-of-contents.component.scss',
  standalone: false,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class BlogTableOfContentsComponent {
  @Input() entries: BlogTocEntry[] = [];

  collapsed = true;

  toggle(): void {
    this.collapsed = !this.collapsed;
  }

  trackById(_index: number, entry: BlogTocEntry): string {
    return entry.id;
  }
}

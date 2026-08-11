import { ChangeDetectionStrategy, Component, Input } from '@angular/core';
import { BlogTagRef } from '../../models/blog-tag-ref.model';

@Component({
  selector: 'app-blog-tags',
  templateUrl: './blog-tags.component.html',
  styleUrl: './blog-tags.component.scss',
  standalone: false,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class BlogTagsComponent {
  @Input() tags: BlogTagRef[] = [];
  @Input() title = 'Tags';

  trackById(_index: number, tag: BlogTagRef): string {
    return tag.id;
  }
}

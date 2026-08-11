import { ChangeDetectionStrategy, Component, Input } from '@angular/core';

/**
 * affiliate-api only supplies a flat author name plus published/updated
 * timestamps on blog articles - no bio, profile image, or social links
 * exist anywhere in the schema. This component only ever renders those
 * three real fields; it never fabricates the rest.
 */
@Component({
  selector: 'app-blog-author',
  templateUrl: './blog-author.component.html',
  styleUrl: './blog-author.component.scss',
  standalone: false,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class BlogAuthorComponent {
  @Input() authorName: string | null = null;
  @Input() publishedAt: string | null = null;
  @Input() updatedAt: string | null = null;
  @Input() readingTimeMinutes = 0;
}

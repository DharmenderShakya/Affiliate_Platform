import { DOCUMENT } from '@angular/common';
import { ChangeDetectionStrategy, Component, EventEmitter, Inject, Input, OnChanges, Output, SimpleChanges } from '@angular/core';
import { BlogTocEntry } from '../../models/blog-toc-entry.model';

/**
 * Renders CMS-provided article HTML. [innerHTML] binding goes through
 * Angular's built-in sanitizer automatically - nothing here bypasses it
 * (no DomSanitizer.bypassSecurityTrustHtml anywhere), so unsafe markup
 * (script tags, unrecognized embeds) is stripped exactly as Angular's
 * default sanitization would strip it for any other [innerHTML] binding.
 *
 * Table-of-contents ids are injected into h2/h3 headings via the
 * SSR-safe injected DOCUMENT (works identically server + browser, same
 * technique as SeoService) - this only adds `id` attributes, it doesn't
 * touch sanitization at all.
 */
@Component({
  selector: 'app-blog-content',
  templateUrl: './blog-content.component.html',
  styleUrl: './blog-content.component.scss',
  standalone: false,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class BlogContentComponent implements OnChanges {
  @Input({ required: true }) content!: string;
  @Output() tocGenerated = new EventEmitter<BlogTocEntry[]>();

  processedContent = '';

  constructor(@Inject(DOCUMENT) private readonly document: Document) {}

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['content']) {
      this.processContent();
    }
  }

  private processContent(): void {
    if (!this.content) {
      this.processedContent = '';
      this.tocGenerated.emit([]);
      return;
    }

    const container = this.document.createElement('div');
    container.innerHTML = this.content;

    const headings = Array.from(container.querySelectorAll('h2, h3'));
    const toc: BlogTocEntry[] = headings.map((heading, index) => {
      const id = `section-${index}`;
      heading.setAttribute('id', id);
      return {
        id,
        label: (heading.textContent ?? '').trim(),
        level: heading.tagName === 'H2' ? 2 : 3,
      };
    });

    this.processedContent = container.innerHTML;
    this.tocGenerated.emit(toc);
  }
}

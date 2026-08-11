import { ChangeDetectionStrategy, Component, Input } from '@angular/core';
import { StoreBlogSummary } from '../../models/store-blog-summary.model';

@Component({
  selector: 'app-blog-card',
  templateUrl: './blog-card.component.html',
  styleUrl: './blog-card.component.scss',
  standalone: false,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class BlogCardComponent {
  @Input({ required: true }) blog!: StoreBlogSummary;

  trackByTagId(_index: number, tag: { id: string }): string {
    return tag.id;
  }
}

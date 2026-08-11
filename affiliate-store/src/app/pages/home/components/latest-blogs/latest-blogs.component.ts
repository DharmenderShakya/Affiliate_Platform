import { Component, Input } from '@angular/core';
import { StoreContentSummary } from '../../../../shared/models/store-content-summary.model';

@Component({
  selector: 'app-latest-blogs',
  templateUrl: './latest-blogs.component.html',
  styleUrl: './latest-blogs.component.scss',
  standalone: false,
})
export class LatestBlogsComponent {
  @Input() posts: StoreContentSummary[] = [];
  @Input() loading = false;

  readonly skeletonItems = Array.from({ length: 4 });
}

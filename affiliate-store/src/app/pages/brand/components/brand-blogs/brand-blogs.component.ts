import { ChangeDetectionStrategy, Component, Input } from '@angular/core';
import { StoreContentSummary } from '../../../../shared/models/store-content-summary.model';

@Component({
  selector: 'app-brand-blogs',
  templateUrl: './brand-blogs.component.html',
  standalone: false,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class BrandBlogsComponent {
  @Input() posts: StoreContentSummary[] = [];
}

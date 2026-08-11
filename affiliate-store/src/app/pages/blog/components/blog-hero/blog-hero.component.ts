import { ChangeDetectionStrategy, Component, Input } from '@angular/core';
import { StoreBlogDetail } from '../../models/store-blog-detail.model';

@Component({
  selector: 'app-blog-hero',
  templateUrl: './blog-hero.component.html',
  styleUrl: './blog-hero.component.scss',
  standalone: false,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class BlogHeroComponent {
  @Input({ required: true }) blog!: StoreBlogDetail;
}

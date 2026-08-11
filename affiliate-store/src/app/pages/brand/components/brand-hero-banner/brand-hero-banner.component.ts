import { ChangeDetectionStrategy, Component, Input } from '@angular/core';
import { Brand } from '../../models/brand.model';

@Component({
  selector: 'app-brand-hero-banner',
  templateUrl: './brand-hero-banner.component.html',
  styleUrl: './brand-hero-banner.component.scss',
  standalone: false,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class BrandHeroBannerComponent {
  @Input({ required: true }) brand!: Brand;
}

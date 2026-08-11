import { Component, Input } from '@angular/core';
import { Banner } from '../../models/banner.model';

@Component({
  selector: 'app-hero-banner',
  templateUrl: './hero-banner.component.html',
  styleUrl: './hero-banner.component.scss',
  standalone: false,
})
export class HeroBannerComponent {
  @Input() banners: Banner[] = [];
  @Input() loading = false;
}

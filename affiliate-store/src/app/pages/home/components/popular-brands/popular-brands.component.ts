import { Component, Input } from '@angular/core';
import { StoreBrandSummary } from '../../../../shared/models/store-brand-summary.model';

@Component({
  selector: 'app-popular-brands',
  templateUrl: './popular-brands.component.html',
  styleUrl: './popular-brands.component.scss',
  standalone: false,
})
export class PopularBrandsComponent {
  @Input() brands: StoreBrandSummary[] = [];
  @Input() loading = false;

  readonly skeletonItems = Array.from({ length: 6 });
}

import { ChangeDetectionStrategy, Component, Input } from '@angular/core';
import { StoreBrandSummary } from '../../../../shared/models/store-brand-summary.model';

@Component({
  selector: 'app-related-brands',
  templateUrl: './related-brands.component.html',
  styleUrl: './related-brands.component.scss',
  standalone: false,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class RelatedBrandsComponent {
  @Input() brands: StoreBrandSummary[] = [];

  trackById(_index: number, brand: StoreBrandSummary): string {
    return brand.id;
  }
}

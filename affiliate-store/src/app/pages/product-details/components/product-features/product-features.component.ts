import { ChangeDetectionStrategy, Component, Input } from '@angular/core';
import { ProductAttribute } from '../../models/product-attribute.model';

const ICON_BY_KEYWORD: Record<string, string> = {
  comfort: 'bi-emoji-smile',
  grip: 'bi-hand-index-thumb',
  durability: 'bi-shield-check',
  breathability: 'bi-wind',
  performance: 'bi-speedometer2',
  weight: 'bi-box-seam',
  water: 'bi-droplet-fill',
  warranty: 'bi-award-fill',
  material: 'bi-layers-fill',
  battery: 'bi-battery-full',
};

@Component({
  selector: 'app-product-features',
  templateUrl: './product-features.component.html',
  styleUrl: './product-features.component.scss',
  standalone: false,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ProductFeaturesComponent {
  @Input() features: ProductAttribute[] = [];

  iconFor(name: string): string {
    const key = name.toLowerCase();
    const match = Object.keys(ICON_BY_KEYWORD).find((keyword) => key.includes(keyword));
    return match ? ICON_BY_KEYWORD[match] : 'bi-check-circle-fill';
  }

  trackById(_index: number, feature: ProductAttribute): string {
    return feature.id;
  }
}

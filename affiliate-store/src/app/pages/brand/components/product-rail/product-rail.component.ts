import { ChangeDetectionStrategy, Component, Input } from '@angular/core';
import { Product } from '../../../../shared/models/product.model';

/**
 * Generic horizontal rail of products — reused for the brand page's
 * Featured/Latest/Best-Selling/Top-Rated sections, which are otherwise
 * identical in structure (only the heading and data source differ).
 */
@Component({
  selector: 'app-product-rail',
  templateUrl: './product-rail.component.html',
  styleUrl: './product-rail.component.scss',
  standalone: false,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ProductRailComponent {
  @Input({ required: true }) title!: string;
  @Input() icon = 'bi-stars';
  @Input() products: Product[] = [];

  trackById(_index: number, product: Product): string {
    return product.id;
  }
}

import { Component, Input } from '@angular/core';
import { Product } from '../../../../shared/models/product.model';

@Component({
  selector: 'app-featured-products',
  templateUrl: './featured-products.component.html',
  styleUrl: './featured-products.component.scss',
  standalone: false,
})
export class FeaturedProductsComponent {
  @Input() products: Product[] = [];
  @Input() loading = false;

  readonly skeletonItems = Array.from({ length: 4 });
}

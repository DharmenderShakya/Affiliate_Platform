import { ChangeDetectionStrategy, Component, Input } from '@angular/core';
import { CategoryPageSectionView } from '../../models/category-page-section.model';

@Component({
  selector: 'app-category-trending-products',
  templateUrl: './trending-products.component.html',
  styleUrl: './trending-products.component.scss',
  standalone: false,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class TrendingProductsComponent {
  @Input({ required: true }) section!: CategoryPageSectionView;

  trackById(_index: number, product: { id: string }): string {
    return product.id;
  }
}

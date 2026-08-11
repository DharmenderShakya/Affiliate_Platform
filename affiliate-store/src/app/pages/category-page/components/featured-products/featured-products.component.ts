import { ChangeDetectionStrategy, Component, Input } from '@angular/core';
import { CategoryPageSectionView } from '../../models/category-page-section.model';

@Component({
  selector: 'app-category-featured-products',
  templateUrl: './featured-products.component.html',
  styleUrl: './featured-products.component.scss',
  standalone: false,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class FeaturedProductsComponent {
  @Input({ required: true }) section!: CategoryPageSectionView;

  trackById(_index: number, product: { id: string }): string {
    return product.id;
  }
}

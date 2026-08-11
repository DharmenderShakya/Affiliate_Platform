import { ChangeDetectionStrategy, Component, Input } from '@angular/core';
import { CategoryPageSectionView } from '../../models/category-page-section.model';

@Component({
  selector: 'app-category-popular-brands',
  templateUrl: './popular-brands.component.html',
  styleUrl: './popular-brands.component.scss',
  standalone: false,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class PopularBrandsComponent {
  @Input({ required: true }) section!: CategoryPageSectionView;

  trackById(_index: number, brand: { id: string }): string {
    return brand.id;
  }
}

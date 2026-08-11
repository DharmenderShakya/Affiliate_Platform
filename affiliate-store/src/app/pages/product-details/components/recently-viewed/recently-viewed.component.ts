import { Component, Input, OnChanges } from '@angular/core';
import { Product } from '../../../../shared/models/product.model';
import { RecentlyViewedService } from '../../services/recently-viewed.service';

@Component({
  selector: 'app-recently-viewed',
  templateUrl: './recently-viewed.component.html',
  styleUrl: './recently-viewed.component.scss',
  standalone: false,
})
export class RecentlyViewedComponent implements OnChanges {
  @Input({ required: true }) currentSlug!: string;

  products: Product[] = [];

  constructor(private readonly recentlyViewedService: RecentlyViewedService) {}

  ngOnChanges(): void {
    this.products = this.recentlyViewedService.getAll(this.currentSlug);
  }

  trackById(_index: number, product: Product): string {
    return product.id;
  }
}

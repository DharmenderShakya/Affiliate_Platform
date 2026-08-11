import { isPlatformBrowser } from '@angular/common';
import { Component, ElementRef, Inject, Input, PLATFORM_ID, ViewChild } from '@angular/core';
import { Product } from '../../../../shared/models/product.model';

@Component({
  selector: 'app-trending-products',
  templateUrl: './trending-products.component.html',
  styleUrl: './trending-products.component.scss',
  standalone: false,
})
export class TrendingProductsComponent {
  @Input() products: Product[] = [];
  @Input() loading = false;

  @ViewChild('scrollTrack') scrollTrack?: ElementRef<HTMLElement>;

  readonly skeletonItems = Array.from({ length: 4 });
  private readonly isBrowser: boolean;

  constructor(@Inject(PLATFORM_ID) platformId: object) {
    this.isBrowser = isPlatformBrowser(platformId);
  }

  scroll(direction: 'prev' | 'next'): void {
    if (!this.isBrowser || !this.scrollTrack) {
      return;
    }
    const track = this.scrollTrack.nativeElement;
    const amount = track.clientWidth * 0.8 * (direction === 'next' ? 1 : -1);
    track.scrollBy({ left: amount, behavior: 'smooth' });
  }
}

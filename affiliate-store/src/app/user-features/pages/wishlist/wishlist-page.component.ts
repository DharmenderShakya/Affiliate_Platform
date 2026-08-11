import { Component, OnInit } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../../environments/environment';
import { SeoService } from '../../../core/services/seo.service';
import { BreadcrumbItem } from '../../../shared/models/breadcrumb-item.model';
import { WishlistItem } from '../../models/wishlist-item.model';
import { WishlistService } from '../../services/wishlist.service';

@Component({
  selector: 'app-wishlist-page',
  templateUrl: './wishlist-page.component.html',
  styleUrl: './wishlist-page.component.scss',
  standalone: false,
})
export class WishlistPageComponent implements OnInit {
  readonly breadcrumbItems: BreadcrumbItem[] = [{ label: 'Wishlist' }];
  readonly items$: Observable<WishlistItem[]>;

  constructor(
    private readonly wishlistService: WishlistService,
    private readonly seo: SeoService,
  ) {
    this.items$ = this.wishlistService.items$;
  }

  ngOnInit(): void {
    this.seo.updatePageSeo({
      title: `Wishlist — ${environment.siteName}`,
      description: 'Products you have saved to your wishlist.',
      canonicalUrl: `${environment.siteUrl}/wishlist`,
      robots: 'noindex, follow',
    });
  }

  remove(productId: string): void {
    this.wishlistService.remove(productId);
  }

  clearAll(): void {
    this.wishlistService.clear();
  }

  shareUrl(slug: string): string {
    return `${environment.siteUrl}/product/${slug}`;
  }

  trackByProductId(_index: number, item: WishlistItem): string {
    return item.product.id;
  }
}

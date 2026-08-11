import { Component, OnInit } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../../environments/environment';
import { SeoService } from '../../../core/services/seo.service';
import { BreadcrumbItem } from '../../../shared/models/breadcrumb-item.model';
import { Product } from '../../../shared/models/product.model';
import { RecentlyViewedService } from '../../../pages/product-details/services/recently-viewed.service';

@Component({
  selector: 'app-recently-viewed-page',
  templateUrl: './recently-viewed-page.component.html',
  styleUrl: './recently-viewed-page.component.scss',
  standalone: false,
})
export class RecentlyViewedPageComponent implements OnInit {
  readonly breadcrumbItems: BreadcrumbItem[] = [{ label: 'Recently Viewed' }];
  readonly products$: Observable<Product[]>;

  constructor(
    private readonly recentlyViewedService: RecentlyViewedService,
    private readonly seo: SeoService,
  ) {
    this.products$ = this.recentlyViewedService.items$;
  }

  ngOnInit(): void {
    this.seo.updatePageSeo({
      title: `Recently Viewed — ${environment.siteName}`,
      description: 'Products you have recently viewed.',
      canonicalUrl: `${environment.siteUrl}/recently-viewed`,
      robots: 'noindex, follow',
    });
  }

  remove(slug: string): void {
    this.recentlyViewedService.remove(slug);
  }

  clearAll(): void {
    this.recentlyViewedService.clear();
  }

  trackBySlug(_index: number, product: Product): string {
    return product.slug;
  }
}

import { Component, OnDestroy, OnInit } from '@angular/core';
import { forkJoin, of, Subject } from 'rxjs';
import { catchError, takeUntil } from 'rxjs/operators';
import { environment } from '../../../../environments/environment';
import { SeoService } from '../../../core/services/seo.service';
import { BreadcrumbItem } from '../../../shared/models/breadcrumb-item.model';
import { StoreProductDetail } from '../../../pages/product-details/models/store-product-detail.model';
import { ProductDetailService } from '../../../pages/product-details/services/product-detail.service';
import { CompareItem } from '../../models/compare-item.model';
import { CompareService, MAX_COMPARE_PRODUCTS } from '../../services/compare.service';

@Component({
  selector: 'app-compare-page',
  templateUrl: './compare-page.component.html',
  styleUrl: './compare-page.component.scss',
  standalone: false,
})
export class ComparePageComponent implements OnInit, OnDestroy {
  readonly breadcrumbItems: BreadcrumbItem[] = [{ label: 'Compare' }];
  readonly maxCompare = MAX_COMPARE_PRODUCTS;

  details: StoreProductDetail[] = [];
  itemCount = 0;
  loading = true;
  error = false;

  private readonly destroy$ = new Subject<void>();

  constructor(
    private readonly compareService: CompareService,
    private readonly productDetailService: ProductDetailService,
    private readonly seo: SeoService,
  ) {}

  ngOnInit(): void {
    this.seo.updatePageSeo({
      title: `Compare Products — ${environment.siteName}`,
      description: 'Compare products side by side on price, rating, specifications and features.',
      canonicalUrl: `${environment.siteUrl}/compare`,
      robots: 'noindex, follow',
    });

    this.compareService.items$.pipe(takeUntil(this.destroy$)).subscribe((items) => {
      this.itemCount = items.length;
      this.loadDetails(items);
    });
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  remove(productId: string): void {
    this.compareService.remove(productId);
  }

  clearAll(): void {
    this.compareService.clear();
  }

  retry(): void {
    this.loadDetails(this.compareService.getAll());
  }

  private loadDetails(items: CompareItem[]): void {
    if (items.length === 0) {
      this.details = [];
      this.loading = false;
      this.error = false;
      return;
    }

    this.loading = true;
    this.error = false;

    forkJoin(
      items.map((item) =>
        this.productDetailService.getDetail(item.product.slug).pipe(catchError(() => of(null))),
      ),
    )
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: (results) => {
          this.details = results.filter((result): result is StoreProductDetail => result !== null);
          this.loading = false;
        },
        error: () => {
          this.error = true;
          this.loading = false;
        },
      });
  }
}

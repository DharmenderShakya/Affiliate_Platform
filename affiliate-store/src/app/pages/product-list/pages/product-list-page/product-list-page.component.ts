import { Component } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { Observable } from 'rxjs';
import { environment } from '../../../../../environments/environment';
import { SeoService } from '../../../../core/services/seo.service';
import { StructuredDataService } from '../../../../core/services/structured-data.service';
import { BreadcrumbItem } from '../../../../shared/models/breadcrumb-item.model';
import { PagedResponse } from '../../../../shared/models/paged-response.model';
import { Product } from '../../../../shared/models/product.model';
import { ProductFilter } from '../../models/product-filter.model';
import { ProductCatalogService } from '../../services/product-catalog.service';
import { StoreBrandService } from '../../../../core/services/store-brand.service';
import { StoreCategoryService } from '../../services/store-category.service';
import { ProductListingPageBase } from '../product-listing-page.base';

@Component({
  selector: 'app-product-list-page',
  templateUrl: './product-list-page.component.html',
  standalone: false,
})
export class ProductListPageComponent extends ProductListingPageBase {
  constructor(
    route: ActivatedRoute,
    router: Router,
    catalogService: ProductCatalogService,
    categoryService: StoreCategoryService,
    brandService: StoreBrandService,
    seo: SeoService,
    structuredData: StructuredDataService,
  ) {
    super(route, router, catalogService, categoryService, brandService, seo, structuredData);
  }

  get pageTitle(): string {
    return 'All Products';
  }

  get breadcrumbItems(): BreadcrumbItem[] {
    return [{ label: 'Products' }];
  }

  protected fetchProducts(filter: ProductFilter): Observable<PagedResponse<Product>> {
    return this.catalogService.list(filter);
  }

  protected seoTitle(): string {
    return `All Products — ${environment.siteName}`;
  }

  protected seoDescription(): string {
    return 'Browse our full catalog of hand-picked products, filterable by category, brand, price and rating.';
  }

  protected canonicalPath(): string {
    return '/products';
  }
}

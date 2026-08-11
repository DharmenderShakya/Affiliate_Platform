import { Component, OnDestroy, OnInit } from '@angular/core';
import { Subject } from 'rxjs';
import { takeUntil } from 'rxjs/operators';
import { environment } from '../../../../../environments/environment';
import { SeoService } from '../../../../core/services/seo.service';
import { STRUCTURED_DATA_IDS, StructuredDataService } from '../../../../core/services/structured-data.service';
import { StoreBrandService } from '../../../../core/services/store-brand.service';
import { BreadcrumbItem } from '../../../../shared/models/breadcrumb-item.model';
import { StoreBrandSummary } from '../../../../shared/models/store-brand-summary.model';

@Component({
  selector: 'app-brand-list',
  templateUrl: './brand-list.component.html',
  styleUrl: './brand-list.component.scss',
  standalone: false,
})
export class BrandListComponent implements OnInit, OnDestroy {
  brands: StoreBrandSummary[] = [];
  loading = true;
  error = false;
  searchTerm = '';

  readonly breadcrumbItems: BreadcrumbItem[] = [{ label: 'Brands' }];

  private readonly destroy$ = new Subject<void>();

  constructor(
    private readonly brandService: StoreBrandService,
    private readonly seo: SeoService,
    private readonly structuredData: StructuredDataService,
  ) {}

  ngOnInit(): void {
    this.updateSeo();
    this.load();
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  get filteredBrands(): StoreBrandSummary[] {
    if (!this.searchTerm.trim()) {
      return this.brands;
    }
    const term = this.searchTerm.trim().toLowerCase();
    return this.brands.filter((brand) => brand.name.toLowerCase().includes(term));
  }

  retry(): void {
    this.load();
  }

  private load(): void {
    this.loading = true;
    this.error = false;
    this.brandService
      .list()
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: (brands) => {
          this.brands = brands;
          this.loading = false;
        },
        error: () => {
          this.loading = false;
          this.error = true;
        },
      });
  }

  private updateSeo(): void {
    const title = `All Brands — ${environment.siteName}`;
    const description = 'Browse every brand we cover — from established names to rising favorites.';
    const canonicalUrl = `${environment.siteUrl}/brands`;

    this.seo.updatePageSeo({ title, description, canonicalUrl, type: 'website' });

    this.seo.setStructuredData(
      STRUCTURED_DATA_IDS.breadcrumb,
      this.structuredData.buildBreadcrumbList([{ label: 'Home', url: '/' }, { label: 'Brands' }]),
    );
  }
}

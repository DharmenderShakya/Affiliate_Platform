import { Component, OnInit } from '@angular/core';
import { finalize } from 'rxjs/operators';
import { environment } from '../../../environments/environment';
import { SeoService } from '../../core/services/seo.service';
import { STRUCTURED_DATA_IDS, StructuredDataService } from '../../core/services/structured-data.service';
import { StoreHomeResponse } from './models/store-home-response.model';
import { StoreHomeService } from './services/store-home.service';

/**
 * Container for the storefront home page. Fetches GET /store/home once and
 * hands slices of the response down to presentational section components —
 * each section receives its own `loading` flag so it can render a skeleton
 * independently while the single aggregate request is in flight.
 */
@Component({
  selector: 'app-home',
  templateUrl: './home.component.html',
  styleUrl: './home.component.scss',
  standalone: false,
})
export class HomeComponent implements OnInit {
  data: StoreHomeResponse | null = null;
  loading = true;
  error = false;

  constructor(
    private readonly storeHomeService: StoreHomeService,
    private readonly seo: SeoService,
    private readonly structuredData: StructuredDataService,
  ) {}

  ngOnInit(): void {
    this.updateSeo();
    this.loadHome();
  }

  loadHome(): void {
    this.loading = true;
    this.error = false;

    this.storeHomeService
      .getHome()
      .pipe(finalize(() => (this.loading = false)))
      .subscribe({
        next: (data) => {
          this.data = data;
          // The hero banner is the page's LCP element but renders as a CSS
          // background-image (see hero-banner.component.html), which can't
          // carry loading/fetchpriority itself — preload is the only lever.
          const firstBanner = data.banners[0];
          if (firstBanner) {
            this.seo.preloadImage(firstBanner.imageUrl);
          }
        },
        error: () => (this.error = true),
      });
  }

  private updateSeo(): void {
    const title = `${environment.siteName} — Shop Smarter, Compare Better`;
    const description =
      'Hand-picked products, honest comparisons and expert buying guides — all in one place, so you can shop with confidence.';

    this.seo.updatePageSeo({
      title,
      description,
      canonicalUrl: environment.siteUrl,
      type: 'website',
    });

    this.seo.setStructuredData(STRUCTURED_DATA_IDS.organization, this.structuredData.buildOrganization());
    this.seo.setStructuredData(STRUCTURED_DATA_IDS.website, this.structuredData.buildWebSite());
  }
}

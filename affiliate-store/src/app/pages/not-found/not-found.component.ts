import { Component, Inject, OnInit, Optional } from '@angular/core';
import { BreadcrumbItem } from '../../shared/models/breadcrumb-item.model';
import { SeoService } from '../../core/services/seo.service';
import { RESPONSE_STATUS, ResponseStatusSetter } from '../../core/seo/response-status.token';

@Component({
  selector: 'app-not-found',
  templateUrl: './not-found.component.html',
  styleUrl: './not-found.component.scss',
  standalone: false,
})
export class NotFoundComponent implements OnInit {
  readonly breadcrumbItems: BreadcrumbItem[] = [{ label: 'Page Not Found' }];

  constructor(
    private readonly seo: SeoService,
    @Optional() @Inject(RESPONSE_STATUS) private readonly responseStatus: ResponseStatusSetter | null,
  ) {}

  ngOnInit(): void {
    // No "entity" of its own, and reachable via client-side navigation from any other
    // route — resetMetadata() clears whatever the previous page left behind (title, OG,
    // Twitter, JSON-LD) instead of just adding a 404 title on top of stale tags.
    this.seo.resetMetadata();
    this.seo.setTitle('Page Not Found — 404');
    // Only present on the server (see src/server.ts) — a real 404 status matters for
    // crawlers hitting this route directly; a client-side navigation here has no
    // response to set a status on.
    this.responseStatus?.status(404);
  }
}

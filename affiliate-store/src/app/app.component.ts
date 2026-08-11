import { Component, OnInit } from '@angular/core';
import { environment } from '../environments/environment';
import { SeoService } from './core/services/seo.service';
import { WebVitalsService } from './core/services/web-vitals.service';

@Component({
  selector: 'app-root',
  templateUrl: './app.component.html',
  standalone: false,
  styleUrl: './app.component.scss',
})
export class AppComponent implements OnInit {
  title = 'affiliate-store';

  constructor(
    private readonly seo: SeoService,
    private readonly webVitals: WebVitalsService,
  ) {}

  ngOnInit(): void {
    this.seo.addPreconnect(new URL(environment.apiBaseUrl).origin);
    this.webVitals.start();
  }
}

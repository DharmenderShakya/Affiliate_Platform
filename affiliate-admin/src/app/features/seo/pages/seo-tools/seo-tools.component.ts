import { Component, OnInit } from '@angular/core';
import { SeoService } from '../../services/seo.service';
import { ToastService } from '../../../../shared/services/toast.service';

type ToolsTab = 'sitemap' | 'robots';

/**
 * Read-only preview of the generated sitemap.xml and robots.txt. Both are built server-side from
 * SitemapEntry/RobotsRule rows, but there's no REST endpoint to manage those rows individually -
 * this page can only show what's already in the database, not edit it.
 */
@Component({
  selector: 'app-seo-tools',
  templateUrl: './seo-tools.component.html',
  styleUrls: ['./seo-tools.component.scss'],
  standalone: false,
})
export class SeoToolsComponent implements OnInit {
  activeTab: ToolsTab = 'sitemap';

  sitemapXml = '';
  sitemapLoading = true;
  sitemapError: string | null = null;

  robotsTxt = '';
  robotsLoading = true;
  robotsError: string | null = null;

  constructor(
    private readonly seoService: SeoService,
    private readonly toast: ToastService,
  ) {}

  ngOnInit(): void {
    this.loadSitemap();
    this.loadRobots();
  }

  onSelectTab(tab: ToolsTab): void {
    this.activeTab = tab;
  }

  onCopy(text: string): void {
    navigator.clipboard
      ?.writeText(text)
      .then(() => this.toast.success('Copied to clipboard.'))
      .catch(() => this.toast.error('Unable to copy to clipboard.'));
  }

  private loadSitemap(): void {
    this.sitemapLoading = true;
    this.seoService.getSitemapXml().subscribe({
      next: (xml) => {
        this.sitemapXml = xml;
        this.sitemapLoading = false;
      },
      error: (error) => {
        this.sitemapLoading = false;
        this.sitemapError = error?.error?.message ?? 'Unable to load sitemap.xml.';
      },
    });
  }

  private loadRobots(): void {
    this.robotsLoading = true;
    this.seoService.getRobotsTxt().subscribe({
      next: (txt) => {
        this.robotsTxt = txt;
        this.robotsLoading = false;
      },
      error: (error) => {
        this.robotsLoading = false;
        this.robotsError = error?.error?.message ?? 'Unable to load robots.txt.';
      },
    });
  }
}

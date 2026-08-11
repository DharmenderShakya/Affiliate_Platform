import { DOCUMENT } from '@angular/common';
import { Inject, Injectable } from '@angular/core';
import { Meta, Title } from '@angular/platform-browser';
import { environment } from '../../../environments/environment';
import { STRUCTURED_DATA_IDS } from './structured-data.service';

export type RobotsDirective = 'index, follow' | 'noindex, follow' | 'noindex, nofollow' | 'index, nofollow';

export interface OpenGraphConfig {
  title: string;
  description: string;
  url: string;
  type?: 'website' | 'article' | 'product';
  image?: string | null;
  siteName?: string;
}

export interface TwitterCardConfig {
  title: string;
  description: string;
  image?: string | null;
  card?: 'summary' | 'summary_large_image';
}

/** Everything a page needs to fully describe itself for search engines and social previews in one call. */
export interface SeoPageConfig {
  title: string;
  description: string;
  canonicalUrl: string;
  /** Always set explicitly — never omit this. Angular's Meta service only ever *updates* tags, so a page
   *  that skips robots silently inherits whatever the previous client-side route left behind (e.g. a
   *  noindex from /search bleeding onto the next page the user clicks into). */
  robots?: RobotsDirective;
  type?: 'website' | 'article' | 'product';
  image?: string | null;
}

/**
 * Central SEO service — the single place every page routes its title, meta
 * description, canonical URL, robots directive, Open Graph and Twitter Card
 * tags, and JSON-LD structured data through. Uses Angular's Title/Meta
 * services (SSR-safe by design) plus the DOCUMENT token directly only for
 * the two tag *types* Angular has no first-class API for (the canonical
 * <link> and <script type="application/ld+json">) — same DOM abstraction
 * Angular Universal already renders through, so this works identically
 * during SSR and in the browser without any browser-only API.
 */
@Injectable({
  providedIn: 'root',
})
export class SeoService {
  constructor(
    private readonly titleService: Title,
    private readonly meta: Meta,
    @Inject(DOCUMENT) private readonly document: Document,
  ) {}

  setTitle(title: string): void {
    this.titleService.setTitle(title);
  }

  setMetaDescription(description: string): void {
    this.meta.updateTag({ name: 'description', content: description });
  }

  setRobots(directive: RobotsDirective): void {
    this.meta.updateTag({ name: 'robots', content: directive });
  }

  setCanonicalUrl(url: string): void {
    let link = this.document.querySelector<HTMLLinkElement>('link[rel="canonical"]');
    if (!link) {
      link = this.document.createElement('link');
      link.setAttribute('rel', 'canonical');
      this.document.head.appendChild(link);
    }
    link.setAttribute('href', url);
  }

  setOpenGraph(config: OpenGraphConfig): void {
    this.meta.updateTag({ property: 'og:type', content: config.type ?? 'website' });
    this.meta.updateTag({ property: 'og:title', content: config.title });
    this.meta.updateTag({ property: 'og:description', content: config.description });
    this.meta.updateTag({ property: 'og:url', content: config.url });
    this.meta.updateTag({ property: 'og:site_name', content: config.siteName ?? environment.siteName });
    if (config.image) {
      this.meta.updateTag({ property: 'og:image', content: config.image });
    } else {
      this.meta.removeTag('property="og:image"');
    }
  }

  setTwitterCard(config: TwitterCardConfig): void {
    this.meta.updateTag({ name: 'twitter:card', content: config.card ?? (config.image ? 'summary_large_image' : 'summary') });
    this.meta.updateTag({ name: 'twitter:title', content: config.title });
    this.meta.updateTag({ name: 'twitter:description', content: config.description });
    if (config.image) {
      this.meta.updateTag({ name: 'twitter:image', content: config.image });
    } else {
      this.meta.removeTag('name="twitter:image"');
    }
  }

  /** One-call convenience for the common case (title/description/robots/canonical/OG/Twitter together) — see SeoPageConfig.robots doc. */
  updatePageSeo(config: SeoPageConfig): void {
    this.setTitle(config.title);
    this.setMetaDescription(config.description);
    this.setRobots(config.robots ?? 'index, follow');
    this.setCanonicalUrl(config.canonicalUrl);
    this.setOpenGraph({ title: config.title, description: config.description, url: config.canonicalUrl, type: config.type, image: config.image });
    this.setTwitterCard({ title: config.title, description: config.description, image: config.image });
  }

  setStructuredData(id: string, data: object): void {
    this.removeStructuredData(id);

    const script = this.document.createElement('script');
    script.type = 'application/ld+json';
    script.id = id;
    script.text = JSON.stringify(data);
    this.document.head.appendChild(script);
  }

  removeStructuredData(id: string): void {
    this.document.getElementById(id)?.remove();
  }

  /**
   * Clears every tag/schema a real content page might have set, then
   * applies safe defaults (site name title, noindex). For pages with no
   * "entity" of their own — 404/error — so they can never inherit stale
   * metadata (including a stale indexable robots tag) from whatever route
   * the user was on before a client-side navigation landed here.
   */
  resetMetadata(): void {
    this.setTitle(environment.siteName);
    this.meta.removeTag('name="description"');
    this.meta.removeTag('property="og:type"');
    this.meta.removeTag('property="og:title"');
    this.meta.removeTag('property="og:description"');
    this.meta.removeTag('property="og:url"');
    this.meta.removeTag('property="og:image"');
    this.meta.removeTag('property="og:site_name"');
    this.meta.removeTag('name="twitter:card"');
    this.meta.removeTag('name="twitter:title"');
    this.meta.removeTag('name="twitter:description"');
    this.meta.removeTag('name="twitter:image"');
    this.setRobots('noindex, follow');
    Object.values(STRUCTURED_DATA_IDS).forEach((id) => this.removeStructuredData(id));
  }

  /**
   * Hints the browser to fetch an above-the-fold image immediately — for
   * elements that can't carry `fetchpriority`/`loading` themselves (e.g.
   * the home hero banner, rendered as a CSS background-image). Call once
   * per page with the single most LCP-relevant image URL, not for every image.
   */
  preloadImage(url: string): void {
    this.document.querySelectorAll('link[rel="preload"][as="image"][data-seo-preload]').forEach((el) => el.remove());
    const link = this.document.createElement('link');
    link.setAttribute('rel', 'preload');
    link.setAttribute('as', 'image');
    link.setAttribute('href', url);
    link.setAttribute('data-seo-preload', 'true');
    this.document.head.appendChild(link);
  }

  /** Speeds up the first API call by letting the browser open the connection to the API origin early. Call once, at app bootstrap. */
  addPreconnect(origin: string): void {
    if (this.document.querySelector(`link[rel="preconnect"][href="${origin}"]`)) {
      return;
    }
    const link = this.document.createElement('link');
    link.setAttribute('rel', 'preconnect');
    link.setAttribute('href', origin);
    this.document.head.appendChild(link);

    const dnsPrefetch = this.document.createElement('link');
    dnsPrefetch.setAttribute('rel', 'dns-prefetch');
    dnsPrefetch.setAttribute('href', origin);
    this.document.head.appendChild(dnsPrefetch);
  }
}

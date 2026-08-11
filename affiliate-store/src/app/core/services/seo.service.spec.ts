import { TestBed } from '@angular/core/testing';
import { Meta, Title } from '@angular/platform-browser';
import { SeoService } from './seo.service';
import { STRUCTURED_DATA_IDS } from './structured-data.service';

describe('SeoService', () => {
  let service: SeoService;
  let meta: Meta;
  let title: Title;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(SeoService);
    meta = TestBed.inject(Meta);
    title = TestBed.inject(Title);
  });

  afterEach(() => {
    document.querySelectorAll('link[rel="canonical"], link[rel="preload"], link[rel="preconnect"], link[rel="dns-prefetch"]').forEach((el) => el.remove());
    Object.values(STRUCTURED_DATA_IDS).forEach((id) => document.getElementById(id)?.remove());
    meta.removeTag('name="description"');
    meta.removeTag('name="robots"');
  });

  it('setTitle() sets the document title', () => {
    service.setTitle('My Page');
    expect(title.getTitle()).toBe('My Page');
  });

  it('setMetaDescription() sets the description meta tag', () => {
    service.setMetaDescription('A description');
    expect(meta.getTag('name="description"')?.content).toBe('A description');
  });

  it('setRobots() sets an explicit robots directive', () => {
    service.setRobots('noindex, follow');
    expect(meta.getTag('name="robots"')?.content).toBe('noindex, follow');
  });

  it('setCanonicalUrl() creates exactly one canonical link and updates it in place on repeat calls', () => {
    service.setCanonicalUrl('https://example.com/a');
    service.setCanonicalUrl('https://example.com/b');
    const links = document.querySelectorAll('link[rel="canonical"]');
    expect(links.length).toBe(1);
    expect(links[0].getAttribute('href')).toBe('https://example.com/b');
  });

  it('setOpenGraph() sets og:* tags and removes og:image when no image is given', () => {
    service.setOpenGraph({ title: 'T', description: 'D', url: 'https://example.com/x', image: 'https://example.com/i.jpg' });
    expect(meta.getTag('property="og:image"')?.content).toBe('https://example.com/i.jpg');

    service.setOpenGraph({ title: 'T', description: 'D', url: 'https://example.com/x', image: null });
    expect(meta.getTag('property="og:image"')).toBeNull();
  });

  it('setTwitterCard() defaults to summary_large_image when an image is present, summary otherwise', () => {
    service.setTwitterCard({ title: 'T', description: 'D', image: 'https://example.com/i.jpg' });
    expect(meta.getTag('name="twitter:card"')?.content).toBe('summary_large_image');

    service.setTwitterCard({ title: 'T', description: 'D', image: null });
    expect(meta.getTag('name="twitter:card"')?.content).toBe('summary');
  });

  it('updatePageSeo() always sets an explicit robots tag, defaulting to index, follow', () => {
    service.updatePageSeo({ title: 'T', description: 'D', canonicalUrl: 'https://example.com/x' });
    expect(meta.getTag('name="robots"')?.content).toBe('index, follow');
  });

  it('updatePageSeo() never leaves a stale robots directive from a previous page (the bug this centralization fixes)', () => {
    service.updatePageSeo({ title: 'Search', description: 'D', canonicalUrl: 'https://example.com/search', robots: 'noindex, follow' });
    expect(meta.getTag('name="robots"')?.content).toBe('noindex, follow');

    // Simulate a client-side navigation to an indexable page that doesn't explicitly think about robots.
    service.updatePageSeo({ title: 'Product', description: 'D', canonicalUrl: 'https://example.com/product/x' });
    expect(meta.getTag('name="robots"')?.content).toBe('index, follow');
  });

  it('setStructuredData()/removeStructuredData() never duplicate a script for the same id', () => {
    service.setStructuredData('test-schema', { '@type': 'Thing', name: 'A' });
    service.setStructuredData('test-schema', { '@type': 'Thing', name: 'B' });
    const scripts = document.querySelectorAll('#test-schema');
    expect(scripts.length).toBe(1);
    expect(JSON.parse(scripts[0].textContent ?? '{}').name).toBe('B');

    service.removeStructuredData('test-schema');
    expect(document.getElementById('test-schema')).toBeNull();
  });

  it('resetMetadata() clears title/description/OG/Twitter/robots and known structured data', () => {
    service.updatePageSeo({ title: 'T', description: 'D', canonicalUrl: 'https://example.com/x', image: 'https://example.com/i.jpg' });
    service.setStructuredData(STRUCTURED_DATA_IDS.product, { '@type': 'Product' });

    service.resetMetadata();

    expect(meta.getTag('name="description"')).toBeNull();
    expect(meta.getTag('property="og:title"')).toBeNull();
    expect(meta.getTag('name="twitter:title"')).toBeNull();
    expect(meta.getTag('name="robots"')?.content).toBe('noindex, follow');
    expect(document.getElementById(STRUCTURED_DATA_IDS.product)).toBeNull();
  });

  it('addPreconnect() adds preconnect + dns-prefetch links once, not duplicated on repeat calls', () => {
    service.addPreconnect('https://api.example.com');
    service.addPreconnect('https://api.example.com');
    expect(document.querySelectorAll('link[rel="preconnect"][href="https://api.example.com"]').length).toBe(1);
  });

  it('preloadImage() adds a single preload link and replaces it on the next page', () => {
    service.preloadImage('https://example.com/hero-1.jpg');
    service.preloadImage('https://example.com/hero-2.jpg');
    const links = document.querySelectorAll('link[rel="preload"][as="image"]');
    expect(links.length).toBe(1);
    expect(links[0].getAttribute('href')).toBe('https://example.com/hero-2.jpg');
  });
});
